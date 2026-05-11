package com.grio.aiagent.tools;

import cn.hutool.core.io.FileUtil;
import com.grio.aiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * 文件操作工具类
 */
public class FileOperationTool {
    private final String FILE_DIR = FileConstant.FILE_SAVE_PATH + "/file";

    @Tool(description = "Read content from a file")
    public String readFile(@ToolParam(description = "Name of a file to read") String filename) {
        String filePath = FILE_DIR + "/" + filename;
        try {
            return FileUtil.readUtf8String(filePath);
        } catch (Exception e) {
            return "Error reading file: " + e.getMessage();
        }

    }

    @Tool(description = "Write content to a file")
    public String writeFile(@ToolParam(description = "Name of a file to write") String filename,
                            @ToolParam(description = "Content to write") String content) {
        String filePath = FILE_DIR + "/" + filename;
        FileUtil.mkdir(FILE_DIR);
        try {
            FileUtil.writeUtf8String(content, filePath);
            return "File written successfully to " + filePath;
        } catch (Exception e) {
            return "Error writing file: " + e.getMessage();
        }
    }
}
