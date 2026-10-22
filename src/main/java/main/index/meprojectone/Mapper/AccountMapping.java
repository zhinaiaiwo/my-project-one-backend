package main.index.meprojectone.Mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import main.index.meprojectone.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AccountMapping extends BaseMapper<User> {


}
