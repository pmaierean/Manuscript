package com.maiereni.manuscript;

import org.apache.commons.lang3.StringUtils;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfReaderContentParser;
import com.itextpdf.text.pdf.parser.SimpleTextExtractionStrategy;
import com.itextpdf.text.pdf.parser.TextExtractionStrategy;
import lombok.extern.slf4j.Slf4j;

import java.io.*;

/**
 * @author Petre Maierean, on 7/23/2025 5:35 AM
 **/
@Slf4j
public class PdfTextExtractor {

    public void extractText(ExtractText command) throws Exception {
        String name = command.getPdf().getName().replace(".pdf", "-%d.txt");
        PdfReader reader = new PdfReader(command.getPdf().toURI().toURL());
        try {
            PdfReaderContentParser parser = new PdfReaderContentParser(reader);
            int max = reader.getNumberOfPages();
            int lastPage = max;
            if (command.getPageEnd() > 0) {
                lastPage = command.getPageEnd();
            }
            log.debug("The file has {} pages", max);
            for(int i=1; i<= max; i++) {
                if (i >= command.getPageStart() && i <= lastPage) {
                    String outFileName = String.format(name, i);
                    File o = new File(command.getOutDir(), outFileName);
                    extractPage(parser, o, i);
                }
            }
        }
        finally {
            reader.close();
        }
    }

    private void extractPage(PdfReaderContentParser parser, File fDest, int pageNumber) throws Exception {
        log.debug("Try extracting content of page {} to {}",  pageNumber, fDest.getName());
        try (
                OutputStream os = new FileOutputStream(fDest);
                PrintWriter out = new PrintWriter(os)
        ) {
            TextExtractionStrategy strategy = parser.processContent(pageNumber, new SimpleTextExtractionStrategy());
            out.println(strategy.getResultantText());
        }
    }

    public static void main(String[] args) {
        try {
            ExtractText extractText = getCommand(args);
            PdfTextExtractor extractor = new PdfTextExtractor();
            extractor.extractText(extractText);
        }
        catch (Exception e) {
            log.error("Failed to produce", e);
        }
    }

    private static ExtractText getCommand(String[] args) {
        if (args.length == 0) {
            throw new RuntimeException("Please specify the path to the pdf file");
        }
        File pdf = new File(args[0]);
        if (!pdf.isFile()) {
            throw new RuntimeException("Cannot find file " + args[0]);
        }
        String sOutDir = args.length > 1 ? args[1] : null;
        File outDir = null;
        if (StringUtils.isNotBlank(sOutDir)) {
            outDir = new File(sOutDir);
        }
        else {
            outDir = new File(pdf.getParentFile(), "extracted");
        }
        if (!outDir.isDirectory()) {
            if (!outDir.mkdirs()) {
                throw new RuntimeException("Could not make output folder at " + sOutDir);
            }
        }

        ExtractText extractor = new ExtractText();
        extractor.setPdf(pdf);
        extractor.setOutDir(outDir);
        if (args.length > 2) {
            extractor.setPageStart(Integer.parseInt(args[2]));
        }
        if (args.length > 3) {
            extractor.setPageEnd(Integer.parseInt(args[3]));
        }
        return extractor;
    }
}