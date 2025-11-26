package wsd.practice2.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import wsd.practice2.post.entity.Post;

public interface PostRepository extends JpaRepository<Post, Long> {

}
