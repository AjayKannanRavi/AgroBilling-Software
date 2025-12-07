package com.yourorg.agrobilling.util;


import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.yourorg.agrobilling.entity.Bill;
import com.yourorg.agrobilling.entity.BillItem;


import java.io.OutputStream;


public class PdfGenerator {
    public static void generateInvoice(Bill bill, OutputStream out) throws Exception {
        Document doc = new Document(PageSize.A4, 36, 36, 54, 36);
        PdfWriter.getInstance(doc, out);
        doc.open();


        Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Font bold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);


// Shop header
        if (bill.getShopName() != null) {
            Paragraph shop = new Paragraph(bill.getShopName(), title);
            shop.setAlignment(Element.ALIGN_CENTER);
            doc.add(shop);
        }
        if (bill.getShopAddress() != null) {
            Paragraph addr = new Paragraph(bill.getShopAddress(), normal);
            addr.setAlignment(Element.ALIGN_CENTER);
            doc.add(addr);
        }
        if (bill.getShopGst() != null) {
            Paragraph gst = new Paragraph("GST: " + bill.getShopGst(), normal);
            gst.setAlignment(Element.ALIGN_CENTER);
            doc.add(gst);
        }


        doc.add(Chunk.NEWLINE);


        PdfPTable meta = new PdfPTable(2);
        meta.setWidthPercentage(100);
        meta.addCell(new Phrase("Bill No: "+bill.getBillNo(), normal));
        meta.addCell(new Phrase("Date: "+(bill.getCreatedDate()!=null?bill.getCreatedDate().toString():""), normal));
        meta.addCell(new Phrase("Customer: "+(bill.getCustomer()!=null?bill.getCustomer().getName():""), normal));
        meta.addCell(new Phrase("Phone: "+(bill.getCustomer()!=null?bill.getCustomer().getPhone():""), normal));
        doc.add(meta);


        doc.add(Chunk.NEWLINE);


        PdfPTable table = new PdfPTable(new float[]{4,1,1,1,1});
        table.setWidthPercentage(100);
        table.addCell(new Phrase("Product", bold));
        table.addCell(new Phrase("Qty", bold));
        table.addCell(new Phrase("Price", bold));
        table.addCell(new Phrase("GST%", bold));
        table.addCell(new Phrase("Total", bold));

        for (BillItem it : bill.getItems()) {
            table.addCell(new Phrase(it.getProduct().getName(), normal));
            table.addCell(new Phrase(String.valueOf(it.getQty()), normal));
            table.addCell(new Phrase(String.format("%.2f", it.getPrice()), normal));
            table.addCell(new Phrase(String.format("%.2f", it.getGstPercent()), normal));
            table.addCell(new Phrase(String.format("%.2f", it.getLineTotal()), normal));
        }
        doc.add(table);


        doc.add(Chunk.NEWLINE);
        Paragraph totals = new Paragraph();
        totals.add(new Phrase("Total: "+String.format("%.2f", bill.getTotalAmount())+"\n", bold));
        totals.add(new Phrase("GST: "+String.format("%.2f", bill.getGstTotal())+"\n", bold));
        totals.add(new Phrase("Final: "+String.format("%.2f", bill.getFinalAmount())+"\n", bold));
        doc.add(totals);


        doc.close();
    }
}