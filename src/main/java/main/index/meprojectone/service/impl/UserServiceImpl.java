package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import main.index.meprojectone.Mapper.AdminInviteMapper;
import main.index.meprojectone.Mapper.UserEmergencyContactMapper;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.Utils.JwtUtil;
import main.index.meprojectone.Utils.RedisUtil;
import main.index.meprojectone.common.Emergency;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.LoginDto;
import main.index.meprojectone.domain.dto.PasswordDto;
import main.index.meprojectone.domain.dto.ProFileDto;
import main.index.meprojectone.domain.dto.RegisterDto;
import main.index.meprojectone.domain.entity.AdminInvite;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.domain.entity.UserEmergencyContact;
import main.index.meprojectone.domain.vo.AdminListVo;
import main.index.meprojectone.domain.vo.ProFileVo;
import main.index.meprojectone.enums.EmergencyContact;
import main.index.meprojectone.enums.InviteCodeStatus;
import main.index.meprojectone.enums.UserType;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IUserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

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

    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]{8,16}$");

    private final AdminInviteMapper adminInviteMapper;
    private final UserEmergencyContactMapper userEmergencyContactMapper;
    private final PasswordEncoder passwordEncoder;
    private final RedisUtil redisUtil;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> Register(RegisterDto registerDto) {

        if (registerDto.getPassword() == null || !PASSWORD_PATTERN.matcher(registerDto.getPassword()).matches()) {
            throw new BizException("密码必须为8~16位，且同时包含字母和数字");
        }

        String email = normalizeEmail(registerDto.getEmail());
        String username = registerDto.getUsername() == null ? "" : registerDto.getUsername().trim();
        if (!StringUtils.hasText(username)) {
            throw new BizException("姓名不能为空");
        }

        UserType role = UserType.fromDesc(registerDto.getUserType());

        if (baseMapper.exists(new LambdaQueryWrapper<User>().eq(User::getEmail, email))) {
            throw new BizException("该邮箱已注册");
        }

        String cachedCode = String.valueOf(redisUtil.get(email));
        if (!StringUtils.hasText(registerDto.getVerificationCode())
                || !Objects.equals(cachedCode, registerDto.getVerificationCode().trim())) {
            throw new BizException("验证码不正确或已过期");
        }

        AdminInvite invite = null;
        if (role == UserType.ADMIN) {
            String inviteCode = registerDto.getInvitationCode() == null
                    ? "" : registerDto.getInvitationCode().trim().toUpperCase(Locale.ROOT);
            if (!StringUtils.hasText(inviteCode)) {
                throw new BizException("管理员注册需要填写邀请码");
            }
            invite = adminInviteMapper.selectOne(new LambdaQueryWrapper<AdminInvite>()
                    .eq(AdminInvite::getInviteCode, inviteCode)
                    .eq(AdminInvite::getStatus, InviteCodeStatus.PENDING)
                    .gt(AdminInvite::getExpireTime, LocalDateTime.now()));
            if (invite == null) {
                throw new BizException("邀请码无效或已过期");
            }
        }

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(registerDto.getPassword()))
                .email(email)
                .role(role)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        save(user);

        if (invite != null) {
            int rows = adminInviteMapper.update(null, new LambdaUpdateWrapper<AdminInvite>()
                    .eq(AdminInvite::getId, invite.getId())
                    .eq(AdminInvite::getStatus, InviteCodeStatus.PENDING)
                    .set(AdminInvite::getStatus, InviteCodeStatus.ALREADY)
                    .set(AdminInvite::getInviteeId, user.getId())
                    .set(AdminInvite::getUsedTime, LocalDateTime.now()));
            if (rows != 1) {
                throw new BizException("邀请码已被使用");
            }
        }

        // 验证码一次性使用
        redisUtil.delete(email);
        return Result.success("注册成功");
    }

    @Override
    public Result<Map<String, Object>> userLogin(LoginDto loginDto) {

        String email = normalizeEmail(loginDto.getEmail());
        UserType role = UserType.fromDesc(loginDto.getUserType());

        User user = baseMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getEmail, email)
                .eq(User::getRole, role));

        if (user == null) {
            throw new BizException("用户不存在或登录入口不正确");
        }

        String loginType = StringUtils.hasText(loginDto.getLoginType()) ? loginDto.getLoginType() : "password";
        if (Objects.equals(loginType, "password")) {
            if (!StringUtils.hasText(loginDto.getPassword())
                    || !passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
                throw new BizException("用户名或密码错误");
            }
        } else if (Objects.equals(loginType, "verificationCode")) {
            String cachedCode = String.valueOf(redisUtil.get(email));
            if (!StringUtils.hasText(loginDto.getVerificationCode())
                    || !Objects.equals(cachedCode, loginDto.getVerificationCode().trim())) {
                throw new BizException("验证码不正确或已过期");
            }
            redisUtil.delete(email);
        } else {
            throw new BizException("不支持的登录方式");
        }

        JwtUtil.TokenPair tokenPair = jwtUtil.createTokens(user);
        return Result.success(buildLoginInfo(user, tokenPair));
    }

    @Override
    public Result<Map<String, Object>> refreshToken(String refreshToken) {
        if (!StringUtils.hasText(refreshToken)) {
            throw new BizException("登录已过期，请重新登录");
        }
        JwtUtil.Payload payload = jwtUtil.parseRefreshToken(refreshToken);
        User user = baseMapper.selectById(payload.userId());
        if (user == null || user.getRole() != payload.role()) {
            throw new BizException("登录状态无效，请重新登录");
        }
        return Result.success(buildLoginInfo(user, jwtUtil.createTokens(user)));
    }

    private Map<String, Object> buildLoginInfo(User user, JwtUtil.TokenPair tokenPair) {
        Map<String, Object> userInfo = new LinkedHashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("type", user.getRole() == null ? UserType.USER.getDesc() : user.getRole().getDesc());
        userInfo.put("avatar", user.getAvatar());
        userInfo.put("accessToken", tokenPair.accessToken());
        userInfo.put("refreshToken", tokenPair.refreshToken());
        userInfo.put("accessExpiresIn", tokenPair.accessExpiresIn());
        userInfo.put("refreshExpiresIn", tokenPair.refreshExpiresIn());
        return userInfo;
    }

    @Override
    public Result<String> updatePassword(Long userId, PasswordDto passwordDto) {

        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        if (passwordDto.getNewPassword() == null || !PASSWORD_PATTERN.matcher(passwordDto.getNewPassword()).matches()) {
            throw new BizException("密码必须为8~16位，且同时包含字母和数字");
        }
        if (!Objects.equals(passwordDto.getNewPassword(), passwordDto.getRePassword())) {
            throw new BizException("两次密码不一致");
        }
        if (!StringUtils.hasText(passwordDto.getOldPassword())
                || !passwordEncoder.matches(passwordDto.getOldPassword(), user.getPassword())) {
            throw new BizException("旧密码不正确");
        }
        if (Objects.equals(passwordDto.getOldPassword(), passwordDto.getNewPassword())) {
            throw new BizException("新密码不能与旧密码相同");
        }

        baseMapper.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getId, userId)
                .set(User::getPassword, passwordEncoder.encode(passwordDto.getNewPassword()))
                .set(User::getUpdateTime, LocalDateTime.now()));

        return Result.success("密码修改成功");
    }

    @Override
    public Result<ProFileVo> getUserProFile(Long userId) {

        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        UserEmergencyContact contact = userEmergencyContactMapper.selectOne(
                new LambdaQueryWrapper<UserEmergencyContact>().eq(UserEmergencyContact::getUserId, userId));

        ProFileVo.ProFileVoBuilder builder = ProFileVo.builder()
                .id(user.getId())
                .name(user.getUsername())
                .mail(user.getEmail())
                .gender(user.getGender())
                .age(user.getAge())
                .phone(user.getPhone())
                .dateOfBirth(user.getBirthDate())
                .avatar(user.getAvatar())
                .createTime(user.getCreateTime())
                .updateTime(user.getUpdateTime());

        if (contact != null) {
            builder.emergency(Emergency.builder()
                    .name(contact.getName())
                    .relationship(contact.getRelationship())
                    .phone(contact.getPhone())
                    .mail(contact.getEmail())
                    .build());
        }
        return Result.success(builder.build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<ProFileVo> updateUser(ProFileDto proFileDto) {

        if (proFileDto.getId() == null) {
            throw new BizException("缺少用户 ID");
        }
        User existing = baseMapper.selectById(proFileDto.getId());
        if (existing == null) {
            throw new BizException("用户不存在");
        }

        String email = normalizeEmail(proFileDto.getMail());
        if (!StringUtils.hasText(email)) {
            throw new BizException("邮箱不能为空");
        }
        if (proFileDto.getDateOfBirth() != null
                && proFileDto.getDateOfBirth().isAfter(LocalDate.now())) {
            throw new BizException("出生日期不能晚于今天");
        }
        if (!email.equals(existing.getEmail())
                && baseMapper.exists(new LambdaQueryWrapper<User>()
                .eq(User::getEmail, email)
                .ne(User::getId, proFileDto.getId()))) {
            throw new BizException("该邮箱已被其他账号使用");
        }

        Integer age = proFileDto.getAge();
        if (proFileDto.getDateOfBirth() != null) {
            age = calculateAge(proFileDto.getDateOfBirth());
        }

        User update = User.builder()
                .id(proFileDto.getId())
                .username(StringUtils.hasText(proFileDto.getName()) ? proFileDto.getName().trim() : null)
                .email(email)
                .phone(proFileDto.getPhone())
                .gender(proFileDto.getGender())
                .birthDate(proFileDto.getDateOfBirth())
                .age(age)
                // 前端传空字符串表示删除头像；传 null 表示不修改
                .avatar(proFileDto.getAvatar())
                .updateTime(LocalDateTime.now())
                .build();
        baseMapper.updateById(update);

        Emergency emergency = proFileDto.getEmergency();
        UserEmergencyContact contact = userEmergencyContactMapper.selectOne(
                new LambdaQueryWrapper<UserEmergencyContact>().eq(UserEmergencyContact::getUserId, proFileDto.getId()));

        if (emergency == null) {
            // 未传 emergency（例如管理员资料页）：保持原应急联系人不变
            return Result.success(getUserProFile(proFileDto.getId()).getData());
        }

        boolean hasEmergency = StringUtils.hasText(emergency.getName());
        if (!hasEmergency) {
            // 用户清空了应急联系人
            if (contact != null) {
                userEmergencyContactMapper.deleteById(contact.getId());
            }
        } else if (contact == null) {
            userEmergencyContactMapper.insert(UserEmergencyContact.builder()
                    .userId(proFileDto.getId())
                    .name(emergency.getName().trim())
                    .relationship(emergency.getRelationship() == null ? EmergencyContact.OTHER : emergency.getRelationship())
                    .phone(emergency.getPhone())
                    .email(emergency.getMail())
                    .build());
        } else {
            userEmergencyContactMapper.update(null, new LambdaUpdateWrapper<UserEmergencyContact>()
                    .eq(UserEmergencyContact::getId, contact.getId())
                    .set(UserEmergencyContact::getName, emergency.getName().trim())
                    .set(UserEmergencyContact::getRelationship,
                            emergency.getRelationship() == null ? EmergencyContact.OTHER : emergency.getRelationship())
                    .set(UserEmergencyContact::getPhone, emergency.getPhone())
                    .set(UserEmergencyContact::getEmail, emergency.getMail()));
        }

        return Result.success(getUserProFile(proFileDto.getId()).getData());
    }

    @Override
    public Result<List<AdminListVo>> getAdminListByName(String name) {
        List<User> users = baseMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getRole, UserType.ADMIN)
                .like(StringUtils.hasText(name), User::getUsername, name));

        return Result.success(users.stream()
                .map(o -> AdminListVo.builder()
                        .avatar(o.getAvatar())
                        .id(o.getId())
                        .name(o.getUsername())
                        .phone(o.getPhone())
                        .build())
                .toList());
    }

    @Override
    public Result<List<AdminListVo>> getAdminList() {
        List<User> users = baseMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getRole, UserType.ADMIN));

        return Result.success(users.stream()
                .map(o -> AdminListVo.builder()
                        .avatar(o.getAvatar())
                        .id(o.getId())
                        .name(o.getUsername())
                        .phone(o.getPhone())
                        .build())
                .toList());
    }

    private static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private static int calculateAge(LocalDate birthDate) {
        int age = Period.between(birthDate, LocalDate.now()).getYears();
        return Math.max(age, 0);
    }
}
