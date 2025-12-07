package com.example.springbootmybatisplus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springbootmybatisplus.entity.SuccessStory;
import com.example.springbootmybatisplus.mapper.SuccessStoryMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.beans.PropertyDescriptor;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class SuccessStoryService {

    private final SuccessStoryMapper successStoryMapper;

    public SuccessStoryService(SuccessStoryMapper successStoryMapper) {
        this.successStoryMapper = successStoryMapper;
    }

    //获取所有
    public List<SuccessStory> getSuccessStores() {
        LambdaQueryWrapper<SuccessStory> queryWrapper = new LambdaQueryWrapper<>();
        return this.successStoryMapper.selectList(queryWrapper);
    }


    //添加
    public SuccessStory createStory(SuccessStory successStory) {
        successStoryMapper.insert(successStory);
        return successStory;
    }


    @Transactional
    public SuccessStory updateStory(Long id, SuccessStory updatedStory) {
        // 1. 根据ID查找记录
        Optional<SuccessStory> optionalStory = Optional.ofNullable(successStoryMapper.selectById(id));

        if (optionalStory.isPresent()) {
            SuccessStory existingStory = optionalStory.get();
            // 2. 复制非空属性（注意参数顺序）
            BeanUtils.copyProperties(updatedStory,existingStory, getNullPropertyNames(updatedStory));

            // 3. 使用updateById替代insert
            successStoryMapper.updateById(existingStory);
            return existingStory;
        } else {
            throw new RuntimeException("案例不存在，ID: " + id);
        }
    }

    // 辅助方法：获取空属性名
    private String[] getNullPropertyNames(Object source) {
        org.springframework.beans.BeanWrapper src = new org.springframework.beans.BeanWrapperImpl(source);
        PropertyDescriptor[] pds = src.getPropertyDescriptors();

        Set<String> emptyNames = new HashSet<>();
        for (PropertyDescriptor pd : pds) {
            Object srcValue = src.getPropertyValue(pd.getName());
            if (srcValue == null) {
                emptyNames.add(pd.getName());
            }
        }
        return emptyNames.toArray(new String[0]);
    }


    public void deleteStory(Integer storyId) {
        successStoryMapper.deleteById(storyId);
    }


}
