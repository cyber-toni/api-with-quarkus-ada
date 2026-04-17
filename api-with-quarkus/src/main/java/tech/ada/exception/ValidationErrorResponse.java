package tech.ada.exception;

import java.util.List;

public record ValidationErrorResponse(List<String> erros) {
}