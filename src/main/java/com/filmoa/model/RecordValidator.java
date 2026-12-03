package com.filmoa.model;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class RecordValidator {

    public record Result(Map<FormField, String> errors) {
        public boolean isValid() {
            return errors.isEmpty();
        }
    }

    // S02 추가 모드 검증 (영화 정보 + 첫 관람)
    public static Result checkNewRecord(String title, String yearText, ViewingDraft viewing) {
        Map<FormField, String> errors = new LinkedHashMap<>();
        validateMovie(title, yearText, errors);
        validateViewing(viewing, errors);
        return new Result(errors);
    }

    // S02 수정 모드 검증 (영화 정보만)
    public static Result checkMovie(String title, String yearText) {
        Map<FormField, String> errors = new LinkedHashMap<>();
        validateMovie(title, yearText, errors);
        return new Result(errors);
    }

    // S03-1 관람 추가/수정 모드 검증 (관람 정보만)
    public static Result checkViewingOnly(ViewingDraft viewing) {
        Map<FormField, String> errors = new LinkedHashMap<>();
        validateViewing(viewing, errors);
        return new Result(errors);
    }

    // 중복 작품 비교용 제목 정규화 (공백 제거 + 소문자 변환)
    public static String titleKey(String title) {
        if (title == null) return "";
        return title.replaceAll("\\s+", "").toLowerCase();
    }

    private static void validateMovie(String title, String yearText, Map<FormField, String> errors) {
        String trimmedTitle = (title == null) ? "" : title.trim();
        if (trimmedTitle.isEmpty()) {
            errors.put(FormField.TITLE, "제목을 입력해 주세요.");
        } else if (trimmedTitle.length() > 100) {
            errors.put(FormField.TITLE, "제목은 100자 이내로 입력해 주세요.");
        }

        if (yearText != null && !yearText.trim().isEmpty()) {
            try {
                int year = Integer.parseInt(yearText.trim());
                int currentYear = LocalDate.now().getYear();
                if (year < 1900 || year > currentYear) {
                    errors.put(FormField.RELEASE_YEAR, "1900~" + currentYear + "년 사이로 입력해 주세요.");
                }
            } catch (NumberFormatException e) {
                errors.put(FormField.RELEASE_YEAR, "숫자 4자리로 입력해 주세요.");
            }
        }
    }

    private static void validateViewing(ViewingDraft viewing, Map<FormField, String> errors) {
        if (viewing.watchedOn() == null) {
            errors.put(FormField.WATCHED_ON, "관람일을 입력해 주세요.");
        } else if (viewing.watchedOn().isAfter(LocalDate.now())) {
            errors.put(FormField.WATCHED_ON, "미래 날짜는 입력할 수 없습니다.");
        }

        if (viewing.platform() == null) {
            errors.put(FormField.PLATFORM, "관람 플랫폼을 선택해 주세요.");
        }

        if (viewing.oneLiner() != null && viewing.oneLiner().length() > 100) {
            errors.put(FormField.ONE_LINER, "한줄평은 100자 이내로 입력해 주세요.");
        }
    }
}