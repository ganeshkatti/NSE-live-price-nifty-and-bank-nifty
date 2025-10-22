package com.PriceAction.service;

import com.PriceAction.dto.NscLivePriceDto;
import com.PriceAction.dto.NseFuturePriceDto;
import com.PriceAction.exception.NseApiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bonigarcia.wdm.WebDriverManager;
import okhttp3.*;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;

import org.openqa.selenium.Cookie;
import java.util.Set;
import java.util.stream.Collectors;




import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class NscLivePriceServiceImpl implements NscLivePriceService {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final OkHttpClient client = new OkHttpClient();

    private static final String API_URL = "https://www.nseindia.com/api/allIndices";
    private static final String NSE_HOME = "https://www.nseindia.com/";
    private static final String NSE_API_URLS = "https://www.nseindia.com/api/quote-derivative?symbol=BANKNIFTY";

    // ------------------ All Indices ------------------

    @Override
    public NscLivePriceDto getIndexData(String indexName) throws Exception {
        List<NscLivePriceDto> allIndices = getAllIndices();
        for (NscLivePriceDto dto : allIndices) {
            if (dto.getIndexSymbol().equalsIgnoreCase(indexName)) {
                return dto;
            }
        }
        throw new RuntimeException("Index not found: " + indexName);
    }

    @Override
    public List<NscLivePriceDto> getSelectedIndicesData() throws Exception {
        List<NscLivePriceDto> allIndices = getAllIndices();
        List<NscLivePriceDto> selected = new ArrayList<>();
        for (NscLivePriceDto dto : allIndices) {
            if ("NIFTY 50".equalsIgnoreCase(dto.getIndexSymbol()) ||
                    "NIFTY BANK".equalsIgnoreCase(dto.getIndexSymbol())) {
                selected.add(dto);
            }
        }
        return selected;
    }

    private List<NscLivePriceDto> getAllIndices() throws IOException {
        // 1️⃣ Get NSE session cookies
        Request homeRequest = new Request.Builder()
                .url(NSE_HOME)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .build();

        Response homeResponse = client.newCall(homeRequest).execute();
        String cookies = homeResponse.header("Set-Cookie", "");
        homeResponse.close();

        // 2️⃣ Call the API with cookies
        Request apiRequest = new Request.Builder()
                .url(API_URL)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .header("Accept", "application/json, text/plain, */*")
                .header("Referer", NSE_HOME)
                .header("Cookie", cookies)
                .build();

        Response response = client.newCall(apiRequest).execute();
        if (!response.isSuccessful()) {
            throw new NseApiException("Failed to fetch NSE API, code: " + response.code());
        }

        String body = response.body().string();
        response.close();

        List<NscLivePriceDto> result = new ArrayList<>();
        JsonNode root = objectMapper.readTree(body);
        JsonNode dataArray = root.path("data");

        for (JsonNode node : dataArray) {
            NscLivePriceDto dto = new NscLivePriceDto();
            dto.setIndexSymbol(node.path("index").asText());
            dto.setLast(node.path("last").asDouble(0));
            dto.setVariation(node.path("variation").asDouble(0));
            dto.setPercentChange(node.path("percentChange").asDouble(0));
            result.add(dto);
        }
        return result;
    }
//
//    private final RestTemplate restTemplate;
//    private final ObjectMapper mapper = new ObjectMapper();
//
//    // ✅ Cache cookies in memory
//    private volatile String cachedCookies = "";
//    private volatile long lastFetchTime = 0;
//
//    @Autowired
//    public NscLivePriceServiceImpl(RestTemplate restTemplate) {
//        this.restTemplate = restTemplate;
//    }
//   /**
//     * Refresh cookies if empty or older than 5 min
//     */
//    private synchronized void refreshCookies() throws IOException {
//        if (!cachedCookies.isEmpty() &&
//                (System.currentTimeMillis() - lastFetchTime) < (5 * 60 * 1000)) {
//            return; // reuse existing cookies
//        }
//
//        OkHttpClient client = new OkHttpClient.Builder()
//                .followRedirects(true)
//                .followSslRedirects(true)
//                .build();
//
//        // 1️⃣ NSE homepage
//        Request homeReq = new Request.Builder()
//                .url("https://www.nseindia.com/")
//                .header("User-Agent", userAgent())
//                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8")
//                .header("Accept-Language", "en-US,en;q=0.9")
//                .header("Connection", "keep-alive")
//                .build();
//
//        List<String> allCookies = new ArrayList<>();
//
//        try (Response homeResp = client.newCall(homeReq).execute()) {
//            allCookies.addAll(homeResp.headers("Set-Cookie"));
//        }
//
//        // 2️⃣ Dummy API to force nseappid
//        Request apiReq = new Request.Builder()
//                .url("https://www.nseindia.com/api/allIndices")
//                .header("User-Agent", userAgent())
//                .header("Referer", "https://www.nseindia.com/")
//                .header("Accept", "application/json, text/plain, */*")
//                .build();
//
//        try (Response apiResp = client.newCall(apiReq).execute()) {
//            allCookies.addAll(apiResp.headers("Set-Cookie"));
//        }
//
//        if (allCookies.isEmpty()) {
//            throw new IOException("No cookies received from NSE");
//        }
//
//        cachedCookies = allCookies.stream()
//                .map(c -> c.split(";", 2)[0])
//                .distinct()
//                .collect(Collectors.joining("; "));
//
//        lastFetchTime = System.currentTimeMillis();
//
//        System.out.println("✅ NSE cookies refreshed: " + cachedCookies);
//    }
//
//
//    @Override
//    public Map<String, Object> fetchBankNiftyFutures(String symbol) throws Exception {
//        // refresh cookies (cached for 15 min)
//        refreshCookies();
//
//        HttpHeaders headers = buildHeaders();
//        headers.set("Cookie", cachedCookies);
//
//        // 🔑 Select correct endpoint
//        String apiUrl = "https://www.nseindia.com/api/quote-derivative?symbol=" + symbol.toUpperCase();
//
//        HttpEntity<String> entity = new HttpEntity<>(headers);
//
//        ResponseEntity<String> resp;
//        try {
//            resp = restTemplate.exchange(apiUrl, HttpMethod.GET, entity, String.class);
//        } catch (Exception ex) {
//            // retry once with fresh cookies
//            refreshCookies();
//            headers = buildHeaders();
//            headers.set("Cookie", cachedCookies);
//            entity = new HttpEntity<>(headers);
//            resp = restTemplate.exchange(apiUrl, HttpMethod.GET, entity, String.class);
//        }
//
//        if (resp.getStatusCode() != HttpStatus.OK) {
//            throw new RuntimeException("NSE API returned status: " + resp.getStatusCodeValue());
//        }
//
//        String body = resp.getBody();
//        if (body == null || body.isEmpty()) {
//            throw new RuntimeException("Empty response from NSE API");
//        }
//
//        JsonNode root = mapper.readTree(body);
//
//        // for BANKNIFTY option chain, futures info is inside records/data
//        if ("BANKNIFTY".equalsIgnoreCase(symbol)) {
//            JsonNode records = root.path("records").path("data");
//            List<Map<String, Object>> futures = new ArrayList<>();
//            for (JsonNode node : records) {
//                if (node.has("CE")) {
//                    JsonNode ce = node.path("CE");
//                    Map<String, Object> rec = new LinkedHashMap<>();
//                    rec.put("strikePrice", ce.path("strikePrice").asDouble());
//                    rec.put("expiryDate", ce.path("expiryDate").asText(""));
//                    rec.put("lastPrice", ce.path("lastPrice").asDouble());
//                    rec.put("change", ce.path("change").asDouble());
//                    rec.put("pChange", ce.path("pChange").asDouble());
//                    futures.add(rec);
//                }
//            }
//            return Map.of("futures", futures);
//        }
//
//        // for NIFTY, same logic you already had
//        List<JsonNode> metadataContainers = new ArrayList<>();
//        findNodesWithField(root, "metadata", metadataContainers);
//
//        List<Map<String, Object>> futures = new ArrayList<>();
//        for (JsonNode node : metadataContainers) {
//            JsonNode metadata = node.get("metadata");
//            if (metadata == null) continue;
//            String instrumentType = metadata.path("instrumentType").asText("");
//            String identifier = metadata.path("identifier").asText("");
//
//            if ("Index Futures".equalsIgnoreCase(instrumentType) || identifier.contains("FUTIDX" + symbol)) {
//                Map<String, Object> record = new LinkedHashMap<>();
//                record.put("identifier", identifier);
//                record.put("expiryDate", metadata.path("expiryDate").asText(null));
//                record.put("lastPrice", metadata.path("lastPrice").asDouble());
//                record.put("change", metadata.path("change").asDouble());
//                record.put("pChange", metadata.path("pChange").asDouble());
//                futures.add(record);
//            }
//        }
//
//        return futures.isEmpty() ? Map.of("message", "No Index Futures found for " + symbol)
//                : Map.of("futures", futures);
//    }
//
//
//    /**
//     * Parse futures data
//     */
//    private Map<String, Object> parseFutures(String symbol, String body) throws Exception {
//        JsonNode root = mapper.readTree(body);
//
//        List<JsonNode> metadataContainers = new ArrayList<>();
//        findNodesWithField(root, "metadata", metadataContainers);
//
//        List<Map<String, Object>> futures = new ArrayList<>();
//
//        for (JsonNode node : metadataContainers) {
//            JsonNode metadata = node.get("metadata");
//            if (metadata == null) continue;
//
//            String instrumentType = metadata.path("instrumentType").asText("");
//            String identifier = metadata.path("identifier").asText("");
//
//            if ("Index Futures".equalsIgnoreCase(instrumentType) || identifier.contains("FUTIDX" + symbol)) {
//                Map<String, Object> record = new LinkedHashMap<>();
//                record.put("identifier", identifier);
//                record.put("expiryDate", metadata.path("expiryDate").asText(null));
//                record.put("lastPrice", metadata.path("lastPrice").asDouble());
//                record.put("change", metadata.path("change").asDouble());
//                record.put("pChange", metadata.path("pChange").asDouble());
//
//                JsonNode tradeInfo = node.path("marketDeptOrderBook").path("tradeInfo");
//                if (!tradeInfo.isMissingNode() && tradeInfo.has("openInterest")) {
//                    record.put("openInterest", tradeInfo.path("openInterest").asLong());
//                }
//
//                futures.add(record);
//            }
//        }
//
//        if (futures.isEmpty()) {
//            return Map.of("message", "No Index Futures found for " + symbol);
//        }
//
//        return Map.of("futures", futures);
//    }
//
//    /**
//     * Build headers with latest cookies
//     */
//    private HttpHeaders buildHeaders() {
//        HttpHeaders headers = new HttpHeaders();
//        headers.set("User-Agent", userAgent());
//        headers.set("Accept", "application/json, text/plain, */*");
//        headers.set("Accept-Encoding", "gzip, deflate, br");
//        headers.set("Accept-Language", "en-US,en;q=0.9");
//        headers.set("Referer", "https://www.nseindia.com/");
//        headers.set("Origin", "https://www.nseindia.com");
//        headers.set("Host", "www.nseindia.com");
//        headers.set("Cache-Control", "no-cache");
//        headers.set("Connection", "keep-alive");
//        headers.set("Cookie", cachedCookies);
//        return headers;
//    }
//
//    private String userAgent() {
//        return "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
//                "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/140.0.0.0 Safari/537.36";
//    }
//
//    private void findNodesWithField(JsonNode node, String fieldName, List<JsonNode> out) {
//        if (node == null) return;
//        if (node.isObject()) {
//            if (node.has(fieldName)) out.add(node);
//            node.fields().forEachRemaining(e -> findNodesWithField(e.getValue(), fieldName, out));
//        } else if (node.isArray()) {
//            for (JsonNode el : node) findNodesWithField(el, fieldName, out);
//        }
//    }


    private final RestTemplate restTemplate;
    private final ObjectMapper mapper = new ObjectMapper();

    // ✅ Cache cookies in memory
    private volatile String cachedCookies = "";
    private volatile long lastFetchTime = 0;

    @Autowired
    public NscLivePriceServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Refresh cookies if empty or older than 5 min
     */
    private synchronized void refreshCookies() throws IOException {
        if (!cachedCookies.isEmpty() &&
                (System.currentTimeMillis() - lastFetchTime) < (5 * 60 * 1000)) {
            return; // reuse existing cookies
        }

        OkHttpClient client = new OkHttpClient.Builder()
                .followRedirects(true)
                .followSslRedirects(true)
                .build();

        // 1️⃣ NSE homepage
        Request homeReq = new Request.Builder()
                .url("https://www.nseindia.com/")
                .header("User-Agent", userAgent())
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8")
                .header("Accept-Language", "en-US,en;q=0.9")
                .header("Connection", "keep-alive")
                .build();

        List<String> allCookies = new ArrayList<>();

        try (Response homeResp = client.newCall(homeReq).execute()) {
            allCookies.addAll(homeResp.headers("Set-Cookie"));
        }

        // 2️⃣ Dummy API to force nseappid
        Request apiReq = new Request.Builder()
                .url("https://www.nseindia.com/api/allIndices")
                .header("User-Agent", userAgent())
                .header("Referer", "https://www.nseindia.com/")
                .header("Accept", "application/json, text/plain, */*")
                .build();

        try (Response apiResp = client.newCall(apiReq).execute()) {
            allCookies.addAll(apiResp.headers("Set-Cookie"));
        }

        if (allCookies.isEmpty()) {
            throw new IOException("No cookies received from NSE");
        }

        cachedCookies = allCookies.stream()
                .map(c -> c.split(";", 2)[0])
                .distinct()
                .collect(Collectors.joining("; "));

        lastFetchTime = System.currentTimeMillis();

        System.out.println("✅ NSE cookies refreshed: " + cachedCookies);
    }

    @Override
    public Map<String, Object> fetchBankNiftyFutures(String symbol) throws Exception {
        refreshCookies();

        HttpHeaders headers = buildHeaders();
        headers.set("Cookie", cachedCookies);

        String apiUrl = "https://www.nseindia.com/api/quote-derivative?symbol=" + symbol.toUpperCase();

        HttpEntity<String> entity = new HttpEntity<>(headers);
        ResponseEntity<String> resp;

        try {
            resp = restTemplate.exchange(apiUrl, HttpMethod.GET, entity, String.class);
        } catch (Exception ex) {
            System.out.println("⚠ Derivative API blocked. Retrying with option-chain...");
            refreshCookies();
            headers = buildHeaders();
            headers.set("Cookie", cachedCookies);
            entity = new HttpEntity<>(headers);

            apiUrl = "https://www.nseindia.com/api/option-chain-indices?symbol=" + symbol.toUpperCase();
            resp = restTemplate.exchange(apiUrl, HttpMethod.GET, entity, String.class);
        }

        if (resp.getStatusCode() != HttpStatus.OK) {
            throw new RuntimeException("NSE API returned status: " + resp.getStatusCodeValue());
        }

        String body = resp.getBody();
        if (body == null || body.isEmpty()) {
            throw new RuntimeException("Empty response from NSE API");
        }

        JsonNode root = mapper.readTree(body);
        List<Map<String, Object>> futures = new ArrayList<>();

        // Case 1: standard derivative API (works for NIFTY, sometimes for BANKNIFTY)
        JsonNode stocks = root.path("stocks");
        if (stocks.isArray()) {
            for (JsonNode stock : stocks) {
                JsonNode metadata = stock.path("metadata");
                if (metadata.isMissingNode()) continue;

                if ("Index Futures".equalsIgnoreCase(metadata.path("instrumentType").asText())) {
                    Map<String, Object> record = new LinkedHashMap<>();
                    record.put("identifier", metadata.path("identifier").asText());
                    record.put("expiryDate", metadata.path("expiryDate").asText());
                    record.put("lastPrice", metadata.path("lastPrice").asDouble());
                    record.put("change", metadata.path("change").asDouble());
                    record.put("pChange", metadata.path("pChange").asDouble());
                    futures.add(record);
                }
            }
        }

        // Case 2: option-chain fallback (BankNifty often lands here)
        if (futures.isEmpty() && root.has("records")) {
            JsonNode data = root.path("records").path("data");
            for (JsonNode node : data) {
                JsonNode meta = node.path("metadata");
                if (!meta.isMissingNode() && "Index Futures".equalsIgnoreCase(meta.path("instrumentType").asText())) {
                    Map<String, Object> record = new LinkedHashMap<>();
                    record.put("identifier", meta.path("identifier").asText());
                    record.put("expiryDate", meta.path("expiryDate").asText());
                    record.put("lastPrice", meta.path("lastPrice").asDouble());
                    record.put("change", meta.path("change").asDouble());
                    record.put("pChange", meta.path("pChange").asDouble());
                    futures.add(record);
                }
            }
        }

        return futures.isEmpty()
                ? Map.of("message", "No Index Futures found for " + symbol)
                : Map.of("futures", futures);
    }


    /**
     * Parse futures data for NIFTY & BANKNIFTY
     */
    private Map<String, Object> parseFutures(String symbol, String body) throws Exception {
        JsonNode root = mapper.readTree(body);

        List<Map<String, Object>> futures = new ArrayList<>();

        JsonNode stocks = root.path("stocks");
        if (stocks.isArray()) {
            for (JsonNode stock : stocks) {
                JsonNode metadata = stock.path("metadata");
                if (metadata.isMissingNode()) continue;

                String instrumentType = metadata.path("instrumentType").asText("");
                String identifier = metadata.path("identifier").asText("");

                if ("Index Futures".equalsIgnoreCase(instrumentType) ||
                        identifier.contains("FUTIDX" + symbol.toUpperCase())) {

                    Map<String, Object> record = new LinkedHashMap<>();
                    record.put("identifier", identifier);
                    record.put("expiryDate", metadata.path("expiryDate").asText(null));
                    record.put("lastPrice", metadata.path("lastPrice").asDouble());
                    record.put("change", metadata.path("change").asDouble());
                    record.put("pChange", metadata.path("pChange").asDouble());

                    futures.add(record);
                }
            }
        }

        // fallback for BANKNIFTY (sometimes only underlyingValue comes)
        if (futures.isEmpty() && root.has("underlyingValue")) {
            Map<String, Object> record = new LinkedHashMap<>();
            record.put("symbol", symbol);
            record.put("underlyingValue", root.path("underlyingValue").asDouble());
            futures.add(record);
        }

        return futures.isEmpty()
                ? Map.of("message", "No Index Futures found for " + symbol)
                : Map.of("futures", futures);
    }

    /**
     * Build headers with latest cookies
     */
    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", userAgent());
        headers.set("Accept", "application/json, text/plain, */*");
        headers.set("Accept-Encoding", "gzip, deflate, br");
        headers.set("Accept-Language", "en-US,en;q=0.9");
        headers.set("Referer", "https://www.nseindia.com/");
        headers.set("Origin", "https://www.nseindia.com");
        headers.set("Host", "www.nseindia.com");
        headers.set("Cache-Control", "no-cache");
        headers.set("Connection", "keep-alive");
        headers.set("X-Requested-With", "XMLHttpRequest"); // 🔑 prevents 401
        headers.set("Cookie", cachedCookies);
        return headers;
    }


    private String userAgent() {
        return "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/140.0.0.0 Safari/537.36";
    }

    private void findNodesWithField(JsonNode node, String fieldName, List<JsonNode> out) {
        if (node == null) return;
        if (node.isObject()) {
            if (node.has(fieldName)) out.add(node);
            node.fields().forEachRemaining(e -> findNodesWithField(e.getValue(), fieldName, out));
        } else if (node.isArray()) {
            for (JsonNode el : node) findNodesWithField(el, fieldName, out);
        }
    }
}


