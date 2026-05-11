package com.grio.aiagent.tools;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WebScrappingToolTest {

    @Test
    void scrapWebPage() {
        WebScrappingTool webScrappingTool = new WebScrappingTool();
        String result = webScrappingTool.scrapWebPage("https://www.baidu.com");
        System.out.println("result = " + result);
        Assertions.assertNotNull( result);
    }
}