package wsd.practice2.post.service;

import static org.springframework.util.StringUtils.hasText;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import wsd.practice2.common.exception.CustomException;
import wsd.practice2.common.exception.ErrorCode;
import wsd.practice2.post.entity.Comment;
import wsd.practice2.post.entity.Post;
import wsd.practice2.post.repository.CommentRepository;
import wsd.practice2.post.repository.PostRepository;
import wsd.practice2.post.request.CommentRequest;
import wsd.practice2.post.request.DeleteRequest;
import wsd.practice2.post.request.PostRequest;
import wsd.practice2.post.response.CommentResponse;
import wsd.practice2.post.response.PostResponse;

@Service
@Transactional
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public PostResponse createPost(PostRequest request) {
        if (!hasText(request.title()) || !hasText(request.content())) {
            throw new CustomException(ErrorCode.BAD_REQUEST);
        }

        Post post = new Post(
                request.title(),
                request.content(),
                request.username(),
                passwordEncoder.encode(request.password())
        );

        Post saved = postRepository.save(post);
        return PostResponse.from(saved);
    }

    public CommentResponse createComment(CommentRequest request, Long postId) {
        if (!hasText(request.content())) {
            throw new CustomException(ErrorCode.BAD_REQUEST);
        }

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND_POST, "postId=" + postId));

        Comment comment = new Comment(
                request.content(),
                request.username(),
                passwordEncoder.encode(request.password())
        );
        Comment saved = commentRepository.save(comment);
        post.addComment(saved);
        return CommentResponse.from(saved);
    }

    public Page<PostResponse> getAllPost(Pageable pageable) {
        return postRepository.findAll(pageable).map(PostResponse::from);
    }

    public PostResponse getPost(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND_POST));

        return PostResponse.from(post);
    }

    public PostResponse updatePost(PostRequest request, Long postId) {
        if (!hasText(request.title()) || !hasText(request.content())) {
            throw new CustomException(ErrorCode.BAD_REQUEST);
        }

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND_POST, "postId=" + postId));

        if (!post.getUsername().equals(request.username())) {
            throw new CustomException(ErrorCode.INVALID_USERNAME_OR_PASSWORD);
        }

        if (!passwordEncoder.matches(request.password(), post.getPassword())) {
            throw new CustomException(ErrorCode.INVALID_USERNAME_OR_PASSWORD);
        }

        post.update(request);
        Post updated = postRepository.save(post);
        return PostResponse.from(updated);
    }

    public CommentResponse updateComment(CommentRequest request, Long commentId) {
        if (!hasText(request.content())) {
            throw new CustomException(ErrorCode.BAD_REQUEST);
        }

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND_COMMENT, "commentId=" + commentId));

        if (!comment.getUsername().equals(request.username())) {
            throw new CustomException(ErrorCode.INVALID_USERNAME_OR_PASSWORD);
        }

        if (!passwordEncoder.matches(request.password(), comment.getPassword())) {
            throw new CustomException(ErrorCode.INVALID_USERNAME_OR_PASSWORD);
        }

        comment.update(request);
        Comment updated = commentRepository.save(comment);
        return CommentResponse.from(updated);
    }

    public void deletePost(DeleteRequest request, Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND_POST, "postId=" + postId));

        if (!post.getUsername().equals(request.username())) {
            throw new CustomException(ErrorCode.INVALID_USERNAME_OR_PASSWORD);
        }

        if (!passwordEncoder.matches(request.password(), post.getPassword())) {
            throw new CustomException(ErrorCode.INVALID_USERNAME_OR_PASSWORD);
        }

        postRepository.delete(post);
    }

    public void deleteComment(DeleteRequest request, Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND_COMMENT, "commentId=" + commentId));

        if (!comment.getUsername().equals(request.username())) {
            throw new CustomException(ErrorCode.INVALID_USERNAME_OR_PASSWORD);
        }

        if (!passwordEncoder.matches(request.password(), comment.getPassword())) {
            throw new CustomException(ErrorCode.INVALID_USERNAME_OR_PASSWORD);
        }

        commentRepository.delete(comment);
    }
}
