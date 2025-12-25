package com.zhang.base.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhang.base.entity.doc.Test;
import com.zhang.base.mapper.TestMapper;
import com.zhang.base.service.TestService;
import org.springframework.stereotype.Service;

/**
 *
 * 基础实现serviceimpl
 *
 * @author zhangxianshuai
 * @since 2025/12/24 13:58
 */
@Service
public class TestServiceImpl extends ServiceImpl<TestMapper, Test> implements TestService {


    @Override
    public void update(Test test) {
        this.update(new LambdaUpdateWrapper<Test>().eq(Test::getThirdCode, test.getThirdCode()).set(Test::getThirdName, test.getThirdName()));
    }
}
