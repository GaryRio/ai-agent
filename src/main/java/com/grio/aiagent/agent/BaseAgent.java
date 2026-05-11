package com.grio.aiagent.agent;

import cn.hutool.core.util.StrUtil;
import com.grio.aiagent.agent.model.AgentState;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 抽象基础代理类，用于管理代理状态和执行流程。
 *
 * 提供状态转换、内存管理和基于步骤的执行循环的基础功能。
 * 子类必须实现step方法。
 */
@Data
@Slf4j
public abstract class BaseAgent {

    // 核心属性
    private String name;

    // 提示
    private String systemPrompt;
    private String nextStepPrompt;

    // 状态
    private AgentState state = AgentState.IDLE;

    // 执行控制
    private int maxSteps = 10;
    private int currentStep = 0;

    // LLM
    private ChatClient chatClient;

    // Memory（需要自主维护会话上下文）
    private List<Message> messageList = new ArrayList<>();

    /**
     * 运行代理
     *
     * @param userPrompt 用户提示词
     * @return 执行结果
     */
    public String run(String userPrompt) {
        //基础校验
        if (state != AgentState.IDLE) {
            throw new RuntimeException("Cannot run agent from state: " + this.state);
        }
        if (StrUtil.isBlank(userPrompt)) {
            throw new RuntimeException("Cannot run agent with empty user prompt");
        }

        //状态更改
        state = AgentState.RUNNING;

        //记录消息上下文
        messageList.add(new UserMessage(userPrompt));

        //保存结果列表
        List<String> stepResults = new ArrayList<>();
        try {
            //执行循环
            for (int i = 0; i < maxSteps && this.state != AgentState.FINISHED; i++) {
                int stepNumber = i + 1;
                currentStep = stepNumber;
                log.info("Executing step {}/{}", stepNumber, maxSteps);
                //单步执行
                String stepResult = "step " + stepNumber + ": " + step();
                stepResults.add(stepResult);
            }

            if (currentStep > maxSteps) {
                state = AgentState.FINISHED;
                stepResults.add("Terminated: reached max steps (" + maxSteps + ")");
            }
            return StrUtil.join("\n", stepResults);
        } catch (Exception e) {
            this.state = AgentState.ERROR;
            log.error("error executing agent: ", e);
            return "执行错误，" + e.getMessage();
        } finally {
            this.cleanup();
        }

    }

    /**
     * 运行代理 流式输出
     *
     * @param userPrompt 用户提示词
     * @return 执行结果
     */
    public SseEmitter runStream(String userPrompt) {
        SseEmitter sseEmitter = new SseEmitter(180000L);
        //使用线程异步处理，避免阻塞主线程
        CompletableFuture.runAsync(() -> {
            //基础校验
            try {
                if (state != AgentState.IDLE) {
                    sseEmitter.send("错误，无法从当前状态运行代理：" + this.state);
                    sseEmitter.complete();
                }
                if (StrUtil.isBlank(userPrompt)) {
                    sseEmitter.send("错误，不能使用空提示词运行代理：" + this.state);
                    sseEmitter.complete();
                }
            } catch (IOException e) {
                sseEmitter.completeWithError(e);
            }

            //状态更改
            state = AgentState.RUNNING;

            //记录消息上下文
            messageList.add(new UserMessage(userPrompt));

            //保存结果列表
            List<String> stepResults = new ArrayList<>();
            try {
                //执行循环
                for (int i = 0; i < maxSteps && this.state != AgentState.FINISHED; i++) {
                    int stepNumber = i + 1;
                    currentStep = stepNumber;
                    log.info("Executing step {}/{}", stepNumber, maxSteps);
                    //单步执行
                    String stepResult = "step " + stepNumber + ": " + step();
                    stepResults.add(stepResult);
                    //输出每一步的结果到SSE
                    sseEmitter.send(stepResult);
                }

                if (currentStep > maxSteps) {
                    state = AgentState.FINISHED;
                    stepResults.add("Terminated: reached max steps (" + maxSteps + ")");
                    sseEmitter.send("执行结束，达到最大步骤（" + maxSteps + "）");
                }
                //正常完成
                sseEmitter.complete();
            } catch (Exception e) {
                this.state = AgentState.ERROR;
                log.error("error executing agent: ", e);
                try {
                    sseEmitter.send("执行错误，" + e.getMessage());
                    sseEmitter.complete();
                } catch (IOException ex) {
                    sseEmitter.completeWithError(ex);
                }
            } finally {
                this.cleanup();
            }
        });

        //设置超时回调
        sseEmitter.onTimeout(() -> {
            this.state = AgentState.ERROR;
            this.cleanup();
            log.warn("SSE Connection Timeout");
        });

        //设置完成回调
        sseEmitter.onCompletion(() -> {
            if (this.state == AgentState.RUNNING) {
                this.state = AgentState.FINISHED;
            }
            this.cleanup();
            log.info("SSE Connection Completed");
        });

        return sseEmitter;
    }

    /**
     * 执行单个步骤
     *
     * @return 步骤执行结果
     */
    public abstract String step();

    /**
     * 清理资源
     */
    protected void cleanup() {
        // 子类可以重写此方法来清理资源
    }
}
