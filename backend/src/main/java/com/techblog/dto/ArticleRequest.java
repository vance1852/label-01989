package com.techblog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class ArticleRequest {
    @NotBlank(message = "标题不能为空")
    private String title;
    private String summary;
    @NotBlank(message = "内容不能为空")
    private String content;
    @NotNull(message = "分类不能为空")
    private Long categoryId;
    private String coverImage;
    /** 0=draft, 1=published */
    private Integer status = 0;
    private List<Long> tagIds;
}
