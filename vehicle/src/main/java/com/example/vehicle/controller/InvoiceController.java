package com.example.vehicle.controller;

import com.example.vehicle.entity.Invoice;
import com.example.vehicle.service.InvoiceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/invoice")
public class InvoiceController {

    private final InvoiceService invoiceService;
    public InvoiceController(InvoiceService invoiceService){
        this.invoiceService = invoiceService;
    }

    @PostMapping
    public String addInvoice(@RequestBody Invoice invoice){
        return  invoiceService.addInvoice(invoice);
    }

    @GetMapping
    public List<Invoice> getAllInvoices(){
        return invoiceService.getAllInvoices();
    }

    @GetMapping("/{invoiceId}")
    public Invoice getInvoiceById(@PathVariable Long invoiceId){
        return invoiceService.getInvoiceById(invoiceId);
    }
}
