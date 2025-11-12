package wsd.practice2.post.controller;

import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import wsd.practice2.common.response.ApiResponse;
import wsd.practice2.post.request.CommentRequest;
import wsd.practice2.post.request.DeleteRequest;
import wsd.practice2.post.request.PostRequest;
import wsd.practice2.post.response.CommentResponse;
import wsd.practice2.post.response.PostResponse;
import wsd.practice2.post.service.PostService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<ApiResponse<PostResponse>> createPost(@RequestBody PostRequest request) {
        PostResponse response = postService.createPost(request);
        return ResponseEntity.created(URI.create("/api/posts/" + response.id())).body(ApiResponse.success(response));
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<ApiResponse<CommentResponse>> createComment(
            @RequestBody CommentRequest request,
            @PathVariable Long postId
    ) {
        CommentResponse response = postService.createComment(request, postId);
        return ResponseEntity.created(URI.create("/api/comments/" + response.id())).body(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedModel<PostResponse>>> getAllPost(Pageable pageable) {
        Page<PostResponse> response = postService.getAllPost(pageable);
        return ResponseEntity.ok(ApiResponse.success(new PagedModel<>(response)));
    }

    @GetMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostResponse>> getPost(@PathVariable Long postId) {
        PostResponse response = postService.getPost(postId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostResponse>> updatePost(
            @RequestBody PostRequest request,
            @PathVariable Long postId
    ) {
        PostResponse response = postService.updatePost(request, postId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(
            @RequestBody CommentRequest request,
            @PathVariable Long commentId
    ) {
        CommentResponse response = postService.updateComment(request, commentId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{postId}")
    public ResponseEntity<ApiResponse<String>> deletePost(
            @RequestBody DeleteRequest request,
            @PathVariable Long postId
    ) {
        postService.deletePost(request, postId);
        return ResponseEntity.ok(ApiResponse.success("삭제 성공"));
    }

    @PostMapping("/{commentId}")
    public ResponseEntity<ApiResponse<String>> deleteComment(
            @RequestBody DeleteRequest request,
            @PathVariable Long commentId
    ) {
        postService.deleteComment(request, commentId);
        return ResponseEntity.ok(ApiResponse.success("삭제 성공"));
    }
}
