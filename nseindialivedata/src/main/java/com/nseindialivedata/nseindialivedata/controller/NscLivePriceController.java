package com.nseindialivedata.nseindialivedata.controller;


import com.nseindialivedata.dto.NscLivePriceDto;
import com.nseindialivedata.service.NscLivePriceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/NscLivePrice")
public class NscLivePriceController {

    private final NscLivePriceService nscLivePriceService;

    public NscLivePriceController(NscLivePriceService nscLivePriceService) {
        this.nscLivePriceService = nscLivePriceService;
    }

    // Fetch single index
    @GetMapping("/{indexName}")
    public NscLivePriceDto getIndexData(@PathVariable String indexName) throws Exception {
        return nscLivePriceService.getIndexData(indexName);
    }

    // Fetch both NIFTY 50 & NIFTY BANK
    @GetMapping("/selected")
    public List<NscLivePriceDto> getSelectedIndicesData() throws Exception {
        return nscLivePriceService.getSelectedIndicesData();
    }

    @GetMapping("/quote")
    public ResponseEntity<?> getQuote(@RequestParam(defaultValue = "BANKNIFTY") String symbol) {
        try {
            Map<String, Object> result = nscLivePriceService.fetchBankNiftyFutures(symbol);
            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", ex.getMessage()));
        }
    }

}
