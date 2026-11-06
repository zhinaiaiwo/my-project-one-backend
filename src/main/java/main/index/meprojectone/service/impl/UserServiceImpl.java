package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import main.index.meprojectone.Mapper.AdminInviteMapper;
import main.index.meprojectone.Mapper.UserEmergencyContactMapper;
import main.index.meprojectone.Utils.RedisUtil;
import main.index.meprojectone.common.Emergency;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.LoginDto;
import main.index.meprojectone.domain.dto.PasswordDto;
import main.index.meprojectone.domain.dto.ProFileDto;
import main.index.meprojectone.domain.dto.RegisterDto;
import main.index.meprojectone.domain.entity.AdminInvite;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.domain.entity.UserEmergencyContact;
import main.index.meprojectone.domain.vo.AdminListVo;
import main.index.meprojectone.domain.vo.ProFileVo;
import main.index.meprojectone.enums.UserType;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IUserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户表（普通用户 / 健康管理员） 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {


    // 预编译，避免每次调用都重新编译正则
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]{8,16}$");
    private final AdminInviteMapper adminInviteMapper;
    private final UserEmergencyContactMapper userEmergencyContactMapper;
    private final PasswordEncoder passwordEncoder;
    private final RedisUtil redisUtil;


    @Override
    public Result<String> updatePassword(Long userId, PasswordDto passwordDto) {

        if (passwordDto.getNewPassword() == null || !PASSWORD_PATTERN.matcher(passwordDto.getNewPassword()).matches()) {
            throw new BizException("密码必须为8~16位，且同时包含字母和数字");
//            return Result.error(500, "密码必须为8~16位，且同时包含字母和数字");
        }

        if (!(Objects.equals(passwordDto.getNewPassword(), passwordDto.getRePassword()))) {
            throw new BizException("两次密码不一致");
        }

        String password = baseMapper.selectById(userId).getPassword();

        if (!(passwordEncoder.matches(passwordDto.getOldPassword(), password))) {
            throw new BizException("旧密码不正确");
        }

        if (Objects.equals(passwordDto.getOldPassword(), passwordDto.getNewPassword())){
            throw new BizException("新密码与旧密码相同");
        }

        User user = User.builder().id(userId).password(passwordEncoder.encode(passwordDto.getNewPassword())).build();
        baseMapper.updateById(user);

        return Result.success("密码修改成功");
    }

    @Override
    public Result<ProFileVo> getUserProFile(Long userId) {

        User user = baseMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getId, userId));
        UserEmergencyContact userEmergencyContact = userEmergencyContactMapper.selectOne(new LambdaQueryWrapper<UserEmergencyContact>().eq(UserEmergencyContact::getUserId, userId));

        ProFileVo proFileVo = ProFileVo.builder().id(user.getId()).name(user.getUsername()).mail(user.getEmail()).gender(user.getGender()).age(user.getAge()).phone(user.getPhone()).dateOfBirth(user.getBirthDate()).build();

        if (!(userEmergencyContact == null)) {
            Emergency emergency = Emergency.builder().name(userEmergencyContact.getName()).relationship(userEmergencyContact.getRelationship()).phone(userEmergencyContact.getPhone()).mail(userEmergencyContact.getEmail()).build();
            proFileVo.setEmergency(emergency);
        }

        return Result.success(proFileVo);
    }

    @Override
    public Result<ProFileVo> updateUser(ProFileDto proFileDto) {

        // todo 提交更改后的信息
        // 1. 需要验证里面的应急联系人有无更改，或为空，
        // 2. 更新里面的信息
        // 3. 调用上面的 获取个人信息的方法

        User user = User.builder().id(proFileDto.getId()).username(proFileDto.getName()).email(proFileDto.getMail()).phone(proFileDto.getPhone()).gender(proFileDto.getGender()).birthDate(proFileDto.getDateOfBirth()).age(proFileDto.getAge()).updateTime(LocalDateTime.now()).build();

        baseMapper.updateById(user);

        ProFileVo data;
        Emergency emergency = proFileDto.getEmergency();
        if (emergency.getName().isEmpty() || (emergency.getMail().isEmpty() && emergency.getPhone().isEmpty())){
            data = getUserProFile(proFileDto.getId()).getData();
            // 不调用更新 Emergency 表
            return Result.success(data);
        }

        if (userEmergencyContactMapper.exists(new LambdaQueryWrapper<UserEmergencyContact>().eq(UserEmergencyContact::getUserId, proFileDto.getId()))) {
            Long id = userEmergencyContactMapper.selectOne(new LambdaQueryWrapper<UserEmergencyContact>().eq(UserEmergencyContact::getUserId, proFileDto.getId())).getId();
            UserEmergencyContact userEmergencyContact = UserEmergencyContact.builder().id(id).userId(proFileDto.getId()).name(proFileDto.getEmergency().getName()).relationship(proFileDto.getEmergency().getRelationship()).phone(proFileDto.getEmergency().getPhone()).email(proFileDto.getEmergency().getMail()).build();
            userEmergencyContactMapper.updateById(userEmergencyContact);
        }else {
            UserEmergencyContact userEmergencyContact = UserEmergencyContact.builder().userId(proFileDto.getId()).name(proFileDto.getEmergency().getName()).relationship(proFileDto.getEmergency().getRelationship()).phone(proFileDto.getEmergency().getPhone()).email(proFileDto.getEmergency().getMail()).build();
            userEmergencyContactMapper.insert(userEmergencyContact);

        }

       data = getUserProFile(proFileDto.getId()).getData();

        return Result.success(data);
    }

    @Override
    public Result<List<AdminListVo>> getAdminListByName(String name) {
        List<User> users = baseMapper.selectList(new LambdaQueryWrapper<User>().eq(User::getRole, 2).like(StringUtils.isNotBlank(name), User::getUsername, name));

        List<AdminListVo> adminListVos = users.stream().map(o -> {
            return AdminListVo.builder()
                    .avatar(o.getAvatar())
                    .id(o.getId())
                    .name(o.getUsername())
                    .phone(o.getPhone())
                    .build();
        }).toList();


        return Result.success(adminListVos);
    }

    @Override
    public Result<List<AdminListVo>> getAdminList() {

        List<User> users = baseMapper.selectList(new LambdaQueryWrapper<User>().eq(User::getRole, 2));

        List<AdminListVo> adminListVos = users.stream().map(o -> {
            return AdminListVo.builder()
                    .avatar(o.getAvatar())
                    .id(o.getId())
                    .name(o.getUsername())
                    .phone(o.getPhone())
                    .build();
        }).toList();


        return Result.success(adminListVos);
    }

    @Override
    public Result<String> Register(RegisterDto registerDto) {

        if (registerDto.getPassword() == null || !PASSWORD_PATTERN.matcher(registerDto.getPassword()).matches()) {
            throw new BizException("密码必须为8~16位，且同时包含字母和数字");
//            return Result.error(500, "密码必须为8~16位，且同时包含字母和数字");
        }

//        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>().eq(User::getEmail, registerDto.getEmail());

        if (baseMapper.exists(new LambdaQueryWrapper<User>().eq(User::getEmail, registerDto.getEmail()))) {
            throw new BizException("用户已存在");
        }

        if (!Objects.equals(redisUtil.get(registerDto.getEmail()), registerDto.getVerificationCode())) {
            throw new BizException("验证码不正确");
        }


        // todo 后面admin注册在这里添加邀请码验证, 并更新邀请码状态

        if (Objects.equals(registerDto.getUserType(), "admin")) {
            if (baseMapper.exists(new LambdaQueryWrapper<User>().eq(User::getRole, UserType.valueOf(registerDto.getUserType())))) {
//                baseMapper.selectOne(new LambdaQueryWrapper<AdminInvite>().eq(AdminInvite::getInviteCode, registerDto.getInvitationCode()).eq(AdminInvite::getStatus, -1))
                AdminInvite invite = adminInviteMapper.selectOne(
                        new LambdaQueryWrapper<AdminInvite>()
                                .eq(AdminInvite::getInviteCode, registerDto.getInvitationCode())
                                .eq(AdminInvite::getStatus, -1));

                if (invite == null) {
                    throw new BizException("邀请码无效");
                }

                int rows = adminInviteMapper.update(null,
                        new LambdaUpdateWrapper<AdminInvite>()
                                .eq(AdminInvite::getId, invite.getId())
                                .eq(AdminInvite::getStatus, 1)
                                .set(AdminInvite::getStatus, -1));
                if (rows == 0){
                    throw new BizException("邀请码已被使用");
                }
            }
        }


        User user = User.builder()
                .username(registerDto.getUsername())
                .password(passwordEncoder.encode(registerDto.getPassword()))
                .email(registerDto.getEmail())
                .role(UserType.valueOf(registerDto.getUserType()))
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        save(user);

        return Result.success();
    }

    @Override
    public Result<Map<String, Object>> userLogin(LoginDto loginDto) {

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>().eq(User::getEmail, loginDto.getEmail()).eq(User::getRole, UserType.fromDesc(loginDto.getUserType()));

        User user = baseMapper.selectOne(queryWrapper);

        if (user == null) {
            throw new BizException("用户不存在");
        }

        // todo 后续需要再成功的地方添加访问用的 token,需要根据 UserType生成对应的token

        Map<String, Object> userInfo = new HashMap<>();

        if (Objects.equals(loginDto.getLoginType(), "password")) {
            if (passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
                userInfo.put("id", user.getId());
                userInfo.put("type", loginDto.getUserType());
                if (Objects.equals(loginDto.getUserType(), "admin")){
                    userInfo.put("Avatar", user.getAvatar());
                }
                return Result.success(userInfo);
            } else {
                throw new BizException("用户名或密码错误");
            }
        }

        if (Objects.equals(loginDto.getLoginType(), "verificationCode")) {
            if (Objects.equals(redisUtil.get(loginDto.getEmail()), loginDto.getVerificationCode())) {
                userInfo.put("id", user.getId());
                userInfo.put("type", loginDto.getUserType());
                if (Objects.equals(loginDto.getUserType(), "admin")){
                    userInfo.put("Avatar", user.getAvatar());
                }
                return Result.success(userInfo);
            } else {
                throw new BizException("验证码不正确");
            }
        }

        throw new BizException("服务异常");
    }

}
