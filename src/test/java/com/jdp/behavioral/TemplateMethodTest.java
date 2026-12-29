package com.jdp.behavioral.templatemethod;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TemplateMethodTest {

    @Test
    void csvReportGeneratorFollowsTemplateWithoutHook() {
        ReportGenerator generator = new CsvReportGenerator();
        String output = generator.generate("Satışlar", List.of("Kalem,10", "Defter,25"));

        String expected = """
                TITLE,Satışlar
                ROW,Kalem,10
                ROW,Defter,25
                TOTAL,2""";
        assertEquals(expected, output);
    }

    @Test
    void markdownReportGeneratorActivatesSummaryHook() {
        ReportGenerator generator = new MarkdownReportGenerator();
        String output = generator.generate("Haftalık Görevler", List.of("Kod incele", "Test yaz"));

        assertTrue(output.startsWith("# Haftalık Görevler\n"));
        assertTrue(output.contains("_Toplam 2 kayıt listeleniyor._"));
        assertTrue(output.contains("- Kod incele\n- Test yaz"));
        assertTrue(output.endsWith("Kayıt sayısı: 2"));
    }

    @Test
    void functionalPipelineWorksWithoutInheritance() {
        FunctionalReportPipeline pipeline = FunctionalReportPipeline.plainText();
        String output = pipeline.generate("Siparişler", List.of("Kahve", "Çay"));

        assertTrue(output.contains("=== SİPARİŞLER ==="));
        assertTrue(output.contains("* Kahve\n* Çay"));
        assertTrue(output.endsWith("Toplam: 2 öğe"));
    }
}
