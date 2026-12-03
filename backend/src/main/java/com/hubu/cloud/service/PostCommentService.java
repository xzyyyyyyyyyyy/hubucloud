package com.hubu.cloud.service;

import com.hubu.cloud.entity.PostComment;
import java.util.List;

public interface PostCommentService {
    PostComment comment(PostComment comment);
    List<PostComment> listByPost(Long postId);
}
