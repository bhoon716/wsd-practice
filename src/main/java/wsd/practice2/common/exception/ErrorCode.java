package wsd.practice2.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    BAD_REQUEST("40000", "잘못된 요청입니다.", HttpStatus.BAD_REQUEST),
    INVALID_USERNAME_OR_PASSWORD("40101", "아이디 또는 비밀번호가 틀렸습니다.", HttpStatus.UNAUTHORIZED),
    NOT_FOUND_POST("40401", "해당 게시글을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    NOT_FOUND_COMMENT("40402", "해당 댓글을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    SERVER_ERROR("500", "서버 내부적으로 오류가 발생했습니다.", HttpStatus.INTERNAL_SERVER_ERROR),
    SERVICE_UNAVAILABLE("503", "일시적으로 서버를 이용할 수 없습니다.", HttpStatus.SERVICE_UNAVAILABLE);

    private final String code;
    private final String message;
    private final HttpStatus status;
}
