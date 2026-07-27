package com.example.todo.service;

import com.example.todo.dto.LottoResultDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 동행복권 로또 조회 API(lt645/selectPstLt645Info.do)로 최근 회차 당첨번호를 가져온다.
 * 최신 회차 번호를 직접 알려주는 엔드포인트가 없어 날짜로 회차를 추정한 뒤, 조회 결과가 없으면 한 회차씩 낮춰 재조회한다.
 * 이 API도 JSON 본문을 text/html Content-Type으로 내려주므로 문자열로 받아 직접 역직렬화한다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LottoResultService {

    private static final LocalDate FIRST_DRAW_DATE = LocalDate.of(2002, 12, 7);
    private static final String API_URL =
            "https://www.dhlottery.co.kr/lt645/selectPstLt645Info.do?srchLtEpsd={round}&_={timestamp}";
    private static final DateTimeFormatter RAW_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final ObjectMapper objectMapper;

    private final RestClient restClient = RestClient.create();

    private volatile LottoResultDto cachedResult;
    private volatile LocalDate cachedDate;

    public LottoResultDto getLatestResult() {
        LocalDate today = LocalDate.now();
        LottoResultDto cached = cachedResult;
        if (cached != null && today.equals(cachedDate)) {
            return cached;
        }

        int round = estimateLatestRound(today);
        LottoResultDto result = fetchRound(round);
        while (result == null && round > 1) {
            round--;
            result = fetchRound(round);
        }

        cachedResult = result;
        cachedDate = today;
        return result;
    }

    private int estimateLatestRound(LocalDate today) {
        long weeksSinceFirstDraw = ChronoUnit.WEEKS.between(FIRST_DRAW_DATE, today);
        return (int) weeksSinceFirstDraw + 1;
    }

    private LottoResultDto fetchRound(int round) {
        try {
            String body = restClient.get()
                    .uri(API_URL, round, System.currentTimeMillis())
                    .retrieve()
                    .body(String.class);

            ApiResponse response = objectMapper.readValue(body, ApiResponse.class);
            if (response.getData() == null
                    || response.getData().getList() == null
                    || response.getData().getList().isEmpty()) {
                return null;
            }
            return toResultDto(response.getData().getList().get(0));
        } catch (Exception e) {
            log.warn("로또 당첨번호 조회 실패, round={}", round, e);
            return null;
        }
    }

    private LottoResultDto toResultDto(Draw draw) {
        LottoResultDto dto = new LottoResultDto();
        dto.setDrwNo(draw.getLtEpsd());
        dto.setDrwNoDate(formatDate(draw.getLtRflYmd()));
        dto.setDrwtNo1(draw.getTm1WnNo());
        dto.setDrwtNo2(draw.getTm2WnNo());
        dto.setDrwtNo3(draw.getTm3WnNo());
        dto.setDrwtNo4(draw.getTm4WnNo());
        dto.setDrwtNo5(draw.getTm5WnNo());
        dto.setDrwtNo6(draw.getTm6WnNo());
        dto.setBnusNo(draw.getBnsWnNo());
        dto.setReturnValue("success");
        return dto;
    }

    private String formatDate(String rawYmd) {
        if (rawYmd == null || rawYmd.length() != 8) {
            return rawYmd;
        }
        return LocalDate.parse(rawYmd, RAW_DATE_FORMAT).toString();
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class ApiResponse {
        private Data data;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class Data {
        private List<Draw> list;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class Draw {
        private Integer ltEpsd;
        private Integer tm1WnNo;
        private Integer tm2WnNo;
        private Integer tm3WnNo;
        private Integer tm4WnNo;
        private Integer tm5WnNo;
        private Integer tm6WnNo;
        private Integer bnsWnNo;
        private String ltRflYmd;
    }
}
