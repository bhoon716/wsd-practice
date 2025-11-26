package wsd.practice2.post.response;

import wsd.practice2.post.entity.Comment;

public record CommentResponse(Long id, String content, String username) {

    public static CommentResponse from(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getUsername()
        );
    }
}
