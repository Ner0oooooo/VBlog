package org.sang.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.sang.bean.Comment;
import org.sang.bean.CommentLike;

import java.util.List;

/**
 * Created by sang on 2023/10/05.
 */
@Mapper
public interface CommentMapper {
    // 添加评论
    int addComment(Comment comment);

    // 根据文章ID获取评论列表
    List<Comment> getCommentsByArticleId(@Param("articleId") Long articleId);

    // 根据评论ID获取评论
    Comment getCommentById(@Param("commentId") Long commentId);

    // 更新评论状态（显示/隐藏）
    int updateCommentStatus(@Param("commentId") Long commentId, @Param("status") Integer status);

    // 删除评论
    int deleteComment(@Param("commentId") Long commentId);

    // 添加评论点赞
    int addCommentLike(CommentLike commentLike);

    // 取消评论点赞
    int deleteCommentLike(@Param("commentId") Long commentId, @Param("userId") Long userId);

    // 获取评论点赞数
    int getCommentLikeCount(@Param("commentId") Long commentId);

    // 判断用户是否已经点赞了该评论
    int isCommentLiked(@Param("commentId") Long commentId, @Param("userId") Long userId);

    // 获取所有评论（管理端）
    List<Comment> getAllComments(@Param("start") Integer start, @Param("count") Integer count, @Param("keywords") String keywords);

    // 获取评论总数（管理端）
    int getCommentCount(@Param("keywords") String keywords);

    // 根据文章ID和用户ID获取评论列表（普通用户）
    List<Comment> getCommentsByArticleIdAndUserId(@Param("articleId") Long articleId, @Param("userId") Long userId);
}