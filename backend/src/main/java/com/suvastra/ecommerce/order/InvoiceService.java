package com.suvastra.ecommerce.order;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.suvastra.ecommerce.address.Address;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class InvoiceService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    public byte[] generateInvoicePdf(Order order) {
        String html = buildInvoiceHtml(order);
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(outputStream);
            builder.run();
            return outputStream.toByteArray();
        } catch (Exception e) {
            log.error("Failed to generate invoice PDF for order {}", order.getOrderNumber(), e);
            throw new IllegalStateException("Failed to generate invoice PDF", e);
        }
    }

    private String buildInvoiceHtml(Order order) {
        Address shipping = order.getShippingAddress();
        StringBuilder itemRows = new StringBuilder();
        for (OrderItem item : order.getItems()) {
            itemRows.append("""
                    <tr>
                        <td>%s</td>
                        <td>%s / %s</td>
                        <td>%s</td>
                        <td style="text-align:right">%.2f</td>
                        <td style="text-align:right">%d</td>
                        <td style="text-align:right">%.2f</td>
                        <td style="text-align:right">%.2f</td>
                    </tr>
                    """.formatted(item.getProductNameSnapshot(), item.getColor(), item.getSize(),
                    item.getSkuSnapshot(), item.getUnitPrice(), item.getQuantity(),
                    item.getGstAmount(), item.getLineTotal()));
        }

        return """
                <html>
                <head>
                <style>
                    body { font-family: 'Helvetica', sans-serif; font-size: 12px; color: #2b2b2b; }
                    h1 { color: #8a1c3b; font-size: 20px; }
                    table { width: 100%%; border-collapse: collapse; margin-top: 16px; }
                    th, td { border: 1px solid #ddd; padding: 6px 8px; font-size: 11px; }
                    th { background-color: #f5eef0; text-align: left; }
                    .totals td { border: none; padding: 3px 8px; }
                    .header-row { display: flex; justify-content: space-between; }
                </style>
                </head>
                <body>
                    <h1>Suvastra — Tax Invoice</h1>
                    <p><strong>Order Number:</strong> %s<br/>
                       <strong>Order Date:</strong> %s<br/>
                       <strong>Payment Method:</strong> %s</p>
                    <p><strong>Shipping Address:</strong><br/>
                       %s<br/>%s%s<br/>%s, %s - %s<br/>%s</p>
                    <table>
                        <thead>
                            <tr>
                                <th>Product</th><th>Variant</th><th>SKU</th>
                                <th>Unit Price</th><th>Qty</th><th>GST</th><th>Line Total</th>
                            </tr>
                        </thead>
                        <tbody>
                            %s
                        </tbody>
                    </table>
                    <table class="totals" style="width:300px; margin-left:auto;">
                        <tr><td>Subtotal</td><td style="text-align:right">₹%.2f</td></tr>
                        <tr><td>Discount</td><td style="text-align:right">-₹%.2f</td></tr>
                        <tr><td>Shipping</td><td style="text-align:right">₹%.2f</td></tr>
                        <tr><td>GST</td><td style="text-align:right">₹%.2f</td></tr>
                        <tr><td><strong>Grand Total</strong></td><td style="text-align:right"><strong>₹%.2f</strong></td></tr>
                    </table>
                </body>
                </html>
                """.formatted(
                order.getOrderNumber(),
                order.getPlacedAt().format(DATE_FORMAT),
                order.getPaymentMethod(),
                shipping.getFullName(), shipping.getAddressLine1(),
                shipping.getAddressLine2() != null ? ", " + shipping.getAddressLine2() : "",
                shipping.getCity(), shipping.getState(), shipping.getPostalCode(), shipping.getPhone(),
                itemRows,
                order.getSubtotal(), order.getDiscountAmount(), order.getShippingCharge(),
                order.getGstAmount(), order.getGrandTotal());
    }
}
