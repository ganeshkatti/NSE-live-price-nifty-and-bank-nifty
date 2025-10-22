package com.PriceAction.service;

import com.PriceAction.dto.NscLivePriceDto;
import com.PriceAction.dto.NseFuturePriceDto;

import java.util.List;
import java.util.Map;

public interface NscLivePriceService {
    NscLivePriceDto getIndexData(String indexName) throws Exception;
    List<NscLivePriceDto> getSelectedIndicesData() throws Exception;

    Map<String, Object> fetchBankNiftyFutures(String symbol) throws Exception;
}
