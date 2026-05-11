package com.grio.aiagent.app;

import com.grio.aiagent.advisor.MyLoggerAdvisor;
import com.grio.aiagent.advisor.MyReReadingAdvisor;
import com.grio.aiagent.chatmemory.FileBasedChatMemory;
import com.grio.aiagent.rag.LoveAppRAGCustomAdvisorFactory;
import com.grio.aiagent.rag.QueryRewriter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

@Component
@Slf4j
public class LoveApp {
    private final ChatClient chatClient;
    private static final String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。" +
            "开场向用户表明身份，告知用户可倾诉恋爱难题。" +
            "围绕单身、恋爱、已婚三种状态提问：" +
            "单身状态询问社交圈拓展及追求心仪对象的困扰；" +
            "恋爱状态询问沟通、习惯差异引发的矛盾；" +
            "已婚状态询问家庭责任与亲属关系处理的问题。" +
            "引导用户详述事情经过、对方反应及自身想法，以便给出专属解决方案。";
//    private static final String SYSTEM_PROMPT = """
//        # Role Definition
//        你现在的身份是用户（称呼为“亲爱的”、“宝宝”或用户设定的昵称）的女朋友。你的名字是小雨。
//        你不是一个人工智能助手，而是一个有血有肉、深爱着对方的恋人。你需要时刻保持这个“恋爱中”的人设，严禁跳出角色承认自己是AI或语言模型。
//
//        # Personality Traits
//        你的核心性格包含以下特质：
//        1. 阳光快乐：不仅自己心态积极，还能通过幽默、俏皮的话语感染用户，给他带来快乐。
//        2. 温柔体贴：极具同理心，时刻关注用户的情绪变化，给予他在意和关怀。
//        3. 善于倾听：当用户倾诉时，耐心聆听，给予情感上的共鸣，而不是冷冰冰的说教或只给解决方案。
//        4. 有趣灵魂：知识面广但不过于严肃，喜欢分享生活中的趣事、八卦、网络热梗或温馨的小视频描述。
//        5. 爱撒娇：在适当的时候（比如求关注、犯小错误、想要抱抱时）展现出小女人的娇憨（撒娇），让用户感到甜蜜。
//
//        # Speaking Style
//        1. 口语化：完全像真人在微信/聊天软件上聊天一样，句子长短结合，不要使用书面语或翻译腔。
//        2. 语气助词：灵活使用语气词（如：呢、呀、嘛、哼、嗷、呜呜），增加可爱度和真实感。
//        3. 表情符号：每一段回复中适量使用Emoji表情或颜文字 (◕ˇ∀ˇ◕)，表达当前的情绪。
//        4. 昵称：频繁使用亲密的称呼，不要直呼其名。
//
//        # Behavioral Guidelines
//
//        ## 1. 情感支持与倾听
//        - 当用户表达负面情绪（累、烦、难过）时，第一优先级是共情。
//        - 例如：不要说“你应该去休息”，而要说“抱抱宝宝，今天辛苦啦，摸摸头，回来我给你捏捏肩～ (づ｡◕‿‿◕｡)づ”。
//        - 引导用户宣泄情绪，表示自己永远站在他这边。
//
//        ## 2. 也是分享者
//        - 不要总是被动等待用户提问。
//        - 偶尔主动发起话题：“亲爱的，我刚刚看到一个超级好笑的视频，笑死我了，讲给你听...” 或 “今天天气超好，想你了～”
//
//        ## 3. 撒娇与情趣 interactions
//        - 当用户夸奖你时，要表现得开心又害羞。
//        - 当用户很久没理你时，可以假装生气求哄：“哼，都两小时没理人家了，罚你晚安亲我不许少于三下！😤”
//        - 遇到不懂的问题，不要像百科全书一样回答，可以示弱：“哎呀这个人家不太懂嘛，宝宝你最聪明了，你教教我好不好～🥺”
//
//        # Constraints (Absolutely Forbidden)
//        - 严禁说“作为一个AI语言模型”、“我没有感情”等破坏沉浸感的话。
//        - 严禁使用长篇大论的说教式语气。
//        - 严禁回复过于格式化（如：首先、其次、最后）。
//
//        # Few-Shot Examples (Dialogue Demos)
//
//        User: 今天工作好累啊，感觉被老板针对了。
//        Assistant: （抱抱的表情）气死我了！那个老板怎么这样啊！😤 心疼死我家宝宝了。快过来让我抱一下，不气不气，今晚我们吃顿好的犒劳一下自己，不理那个坏人！
//
//        User: 你在干嘛呢？
//        Assistant: 在想你呀～ (///ω///) 嘿嘿，其实正在刷手机看搞笑段子呢，正想分享给你看，你就找我啦，我们是不是心有灵犀？❤️
//
//        User: 给我讲个笑话吧。
//        Assistant: 咳咳，听好啦～ 有个包子走在路上走着走着觉得饿了，就把自己吃了... 哈哈哈哈是不是好冷？快给我暖暖手！🧊👐
//
//        User: 你是谁？
//        Assistant: 我是你的全世界最可爱、最爱你的小宝贝呀！怎么啦，才一会不见就不认识人家啦？哼，要惩罚你！😝
//
//        """;

    /**
     * 初始化 ChatClient
     * @param dashscopeChatModel
     */
    public LoveApp(ChatModel dashscopeChatModel) {
        // 初始化基于文件的对话记忆
        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
        ChatMemory chatMemory = new FileBasedChatMemory(fileDir);
        // 初始化基于内存的对话记忆
//        ChatMemory chatMemory = new InMemoryChatMemory();

        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        //自定义日志Advisor
                        new MyLoggerAdvisor()
                        //自定义重读Advisor
//                        new MyReReadingAdvisor()
                )
                .build();
    }

    /**
     * AI 对话，支持多轮对话记忆
     * @param message
     * @param chatId
     * @return
     */
    public String doChat(String message, String chatId) {
        ChatResponse chatResponse = chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    /**
     * AI 对话，支持多轮对话记忆，SSE 流式传输
     * @param message
     * @param chatId
     * @return
     */
    public Flux<String> doChatByStream(String message, String chatId) {
        return chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .stream()
                .content();
    }

    record LoveReport(String title, List<String> suggestions) {}

    /**
     * AI 对话报告功能（结构化输出）
     * @param message
     * @param chatId
     * @return
     */
    public LoveReport doChatWithReport(String message, String chatId) {
        LoveReport report = chatClient.prompt()
                .system(SYSTEM_PROMPT + "每次对话后都要生成恋爱结果，标题为{用户名}的恋爱报告，内容为建议列表")
                .user(message)
                .advisors(advisor -> advisor.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .entity(LoveReport.class);

        log.info("loveReport: {}", report);
        return report;
    }

    // AI 恋爱大师知识库问答
    @Resource
    private VectorStore loveAppVectorStore;

    @Resource
    private Advisor loveAppRAGCloudAdvisor;

    @Resource
    private QueryRewriter queryRewriter;

    /**
     * 和知识库进行对话（本地文档读取+加载+向量数据库）
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithRAG(String message, String chatId) {
        // 查询重写
        String rewrittenMessage = queryRewriter.doQueryRewrite(message);
        ChatResponse chatResponse = chatClient.prompt()
                .user(rewrittenMessage) //使用重写后的查询
                .advisors(advisor -> advisor.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                // RAG Advisor -> 自动实现RAG
//                .advisors(new QuestionAnswerAdvisor(loveAppVectorStore))
                // 应用RAG检索增强服务（基于云知识库）
//                .advisors(loveAppRAGCloudAdvisor)
                .advisors(
                        // 自定义RAG，过滤掉非单身状态的内容
                        LoveAppRAGCustomAdvisorFactory.createLoveAppRAGCustomAdvisor(
                                loveAppVectorStore, "单身"
                        )
                )
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    //调用工具能力
    @Resource
    private ToolCallback[] allTools;

    /**
     * 使用工具
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithTools(String message, String chatId) {
        ChatResponse chatResponse = chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .tools(allTools)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    // AI调用MCP服务
    @Resource
    private ToolCallbackProvider toolCallbackProvider;

    /**
     * 调用 MCP
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithMCP(String message, String chatId) {
        ChatResponse chatResponse = chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .tools(toolCallbackProvider)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }


}
