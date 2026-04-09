package com.techblog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("blog_article_favorite")
public class BlogArticleFavorite {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long articleId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
