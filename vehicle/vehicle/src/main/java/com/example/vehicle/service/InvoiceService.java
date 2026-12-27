package com.example.vehicle.service;

import com.example.vehicle.execption.ServiceNotFoundExecption;
import com.example.vehicle.entity.Invoice;
import com.example.vehicle.repository.InvoiceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public String addInvoice(Invoice invoice){
        invoice.setInvoiceId(null); // never overwrite an existing invoice
        prepare(invoice);
        invoiceRepository.save(invoice);
        return "Invoice added";
    }

    public List<Invoice> getAllInvoices(){
        return invoiceRepository.findAll();
    }

    public Invoice getInvoiceById(Long invoiceId){
        return invoiceRepository.findById(invoiceId).orElseThrow(() -> new ServiceNotFoundExecption("Invoice not found"));
    }

    /** Validates the amount and fills in the number and payment status. */
    public void prepare(Invoice invoice) {
        if (!(invoice.getAmount() > 0)) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Amount must be greater than zero");
        }
        if (invoice.getInvoiceNumber() == null || invoice.getInvoiceNumber().isBlank()) {
            invoice.setInvoiceNumber("INV-" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        String status = invoice.getPaymentStatus() == null || invoice.getPaymentStatus().isBlank()
                ? "UNPAID" : invoice.getPaymentStatus().trim().toUpperCase();
        if (!java.util.Set.of("UNPAID", "PENDING", "PAID").contains(status)) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Payment status must be UNPAID, PENDING or PAID");
        }
        invoice.setPaymentStatus(status);
    }
}
