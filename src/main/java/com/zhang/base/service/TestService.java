package com.zhang.base.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhang.base.entity.doc.Test;

/**
 *
 * 基础实现service
 *
 * @author zhangxianshuai
 * @since 2025/12/24 13:56
 */
public interface TestService extends IService<Test> {

    void update(Test test);
}
