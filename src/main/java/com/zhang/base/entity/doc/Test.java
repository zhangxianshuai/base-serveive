package com.zhang.base.entity.doc;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 *
 * 测试类
 *
 * @author zhangxianshuai
 * @since 2025/12/24 13:52
 */
@Data
@TableName("li_third")
public class Test implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "平台编码")
    private String thirdCode;

    @Schema(title = "平台名称")
    private String thirdName;

    @Schema(title = "店铺id")
    private String storeId;

    @Schema(title = "第三方平台url")
    private String thirdUrl;

    @Schema(title = "第三方appId")
    private String thirdAppId;

    @Schema(title = "第三方密钥")
    private String thirdSecret;

    @Schema(title = "是否转换商品分类")
    private Boolean parseCategory;

    @Schema(title = "是否转换行政地区")
    private Boolean parseRegion;
}
