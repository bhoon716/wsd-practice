package wsd.practice2.post.response;

import java.util.List;
import wsd.practice2.post.entity.Post;

public record PostResponse(Long id, String title, String content, String username, List<CommentResponse> comments) {

    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getUsername(),
                post.getComments().stream()
                        .map(CommentResponse::from)
                        .toList()
        );
    }
}
