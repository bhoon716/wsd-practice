package wsd.practice2.common.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import wsd.practice2.common.response.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ApiResponse<String>> handleCustomException(CustomException exception) {
        ErrorCode errorCode = exception.getErrorCode();
        String detail = exception.getDetail();
        ApiResponse<String> body = ApiResponse.fail(errorCode.getCode(), errorCode.getMessage(), detail);
        return ResponseEntity.status(errorCode.getStatus()).body(body);
    }
}

