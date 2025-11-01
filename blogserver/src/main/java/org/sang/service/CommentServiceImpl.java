package org.sang.service;

import org.sang.bean.Comment;
import org.sang.bean.CommentLike;
import org.sang.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Created by sang on 2023/10/05.
 */
@Service
@Transactional
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Override
    public int addComment(Comment comment) {
        return commentMapper.addComment(comment);
    }

    @Override
    public List<Comment> getCommentsByArticleId(Long articleId) {
        return commentMapper.getCommentsByArticleId(articleId);
    }

    @Override
    public Comment getCommentById(Long commentId) {
        return commentMapper.getCommentById(commentId);
    }

    @Override
    public int updateCommentStatus(Long commentId, Integer status) {
        return commentMapper.updateCommentStatus(commentId, status);
    }

    @Override
    public int deleteComment(Long commentId) {
        return commentMapper.deleteComment(commentId);
    }

    @Override
    public int addCommentLike(CommentLike commentLike) {
        return commentMapper.addCommentLike(commentLike);
    }

    @Override
    public int deleteCommentLike(Long commentId, Long userId) {
        return commentMapper.deleteCommentLike(commentId, userId);
    }

    @Override
    public int getCommentLikeCount(Long commentId) {
        return commentMapper.getCommentLikeCount(commentId);
    }

    @Override
    public boolean isCommentLiked(Long commentId, Long userId) {
        int count = commentMapper.isCommentLiked(commentId, userId);
        return count > 0;
    }

    @Override
    public List<Comment> getAllComments(Integer page, Integer count, String keywords) {
        int start = (page - 1) * count;
        return commentMapper.getAllComments(start, count, keywords);
    }

    @Override
    public int getCommentCount(String keywords) {
        return commentMapper.getCommentCount(keywords);
    }
}