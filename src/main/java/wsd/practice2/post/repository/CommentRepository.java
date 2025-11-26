package wsd.practice2.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import wsd.practice2.post.entity.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {
}
