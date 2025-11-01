package org.sang.service;

import org.sang.bean.Comment;
import org.sang.bean.CommentLike;
import java.util.List;

/**
 * Created by sang on 2023/10/05.
 */
public interface CommentService {
    // 添加评论
    int addComment(Comment comment);

    // 根据文章ID获取评论列表
    List<Comment> getCommentsByArticleId(Long articleId);

    // 根据文章ID和用户ID获取评论列表
    List<Comment> getCommentsByArticleIdAndUserId(Long articleId, Long userId);

    // 根据评论ID获取评论
    Comment getCommentById(Long commentId);

    // 更新评论
    int updateComment(Comment comment);

    // 更新评论状态（显示/隐藏）
    int updateCommentStatus(Long commentId, Integer status);

    // 删除评论
    int deleteComment(Long commentId);

    // 添加评论点赞
    int addCommentLike(CommentLike commentLike);

    // 取消评论点赞
    int deleteCommentLike(Long commentId, Long userId);

    // 获取评论点赞数
    int getCommentLikeCount(Long commentId);

    // 判断用户是否已经点赞了该评论
    boolean isCommentLiked(Long commentId, Long userId);

    // 获取所有评论（管理端）
    List<Comment> getAllComments(Integer page, Integer count, String keywords);

    // 获取评论总数（管理端）
    int getCommentCount(String keywords);
}