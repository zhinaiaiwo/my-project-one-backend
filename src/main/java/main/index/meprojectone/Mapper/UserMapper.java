package main.index.meprojectone.Mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import main.index.meprojectone.domain.entity.AdminInvite;
import main.index.meprojectone.domain.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 * 用户表（普通用户 / 健康管理员） Mapper 接口
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
public interface UserMapper extends BaseMapper<User> {

}
