package com.grio.aiagent.tools;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TerminalOperationToolTest {

    @Test
    void executeTerminalCommand() {
        TerminalOperationTool terminalOperationTool = new TerminalOperationTool();
        String cmd = "dir";
        String result = terminalOperationTool.executeTerminalCommand(cmd);
        Assertions.assertNotNull(result);
    }
}