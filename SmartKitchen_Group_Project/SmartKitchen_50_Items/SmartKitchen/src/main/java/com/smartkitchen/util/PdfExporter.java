package com.smartkitchen.util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.smartkitchen.model.Item;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/** Third-party library: OpenPDF creates the shopping list PDF. */
public final class PdfExporter {

    private PdfExporter() {
    }

    public static void exportShoppingList(File file, String username, List<Item> items)
            throws IOException {
        Document document = new Document(PageSize.A4, 40, 40, 50, 50);
        try (FileOutputStream out = new FileOutputStream(file)) {
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);

            document.add(new Paragraph("SmartKitchen Shopping List", titleFont));
            document.add(new Paragraph("Prepared for " + username + " on "
                    + DateUtil.format(LocalDate.now()), normalFont));
            document.add(new Paragraph(" "));

            if (items.isEmpty()) {
                document.add(new Paragraph(
                        "All items are at or above their minimum stock. Nothing to buy.", normalFont));
            } else {
                PdfPTable table = new PdfPTable(new float[] {4f, 1.5f, 1.5f, 1.5f});
                table.setWidthPercentage(100);
                for (String heading : new String[] {"Item", "Stock", "Minimum", "Buy"}) {
                    PdfPCell header = new PdfPCell(new Phrase(heading, boldFont));
                    header.setBackgroundColor(new Color(220, 235, 225));
                    header.setPadding(6f);
                    table.addCell(header);
                }
                for (Item item : items) {
                    addCell(table, item.getItemName(), normalFont);
                    addCell(table, FormatUtil.quantity(item.getQuantity()), normalFont);
                    addCell(table, FormatUtil.quantity(item.getMinStock()), normalFont);
                    addCell(table, FormatUtil.quantity(item.getQuantityToBuy()), boldFont);
                }
                document.add(table);
            }
            document.close();
        } catch (DocumentException e) {
            throw new IOException("Could not create the PDF: " + e.getMessage(), e);
        }
    }

    private static void addCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(6f);
        table.addCell(cell);
    }
}
