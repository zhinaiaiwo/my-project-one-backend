create table if not exists user
(
    id           int                 not null unique primary key comment '用户 ID',
    username     varchar(255)        not null comment '用户名',
    password     varchar(255)        not null comment '用户密码',
    mail         varchar(255) unique not null comment '用户邮箱',
    family       int comment '用户家庭情况， null：未加入家庭，其他加入家庭的 ID',
    admin        int comment '用户绑定管理员',
    gender       char(3) comment '性别',
    dateOf_birth varchar(255) comment '出生日期',
    age          int comment '年龄',
    phone        varchar(255) comment '联系方式（手机号）',

    is_delete    boolean             not null default false comment '是否已删除，false：否， true：是'
);

create table if not exists admin
(
    id        int                 not null unique primary key comment '管理员的 ID',
    name      varchar(255)        not null comment '管理员姓名',
    mail      varchar(255) unique not null comment '管理员账号的邮箱',
    password  varchar(255)        not null comment '管理员账号密码',
    avatar    varchar(255)        not null comment '头像链接',

    is_delete boolean             not null default false comment '是否已删除，false：否， true：是'
);

create table if not exists user_emergency
(
    user_id        int          not null comment '用户 ID',
    emergency_name varchar(255) not null comment '应急联系人姓名',
    relationship   int          not null comment '关系',
    phone          varchar(255) comment '应急联系人联系方式',
    mail           varchar(255) comment '应急联系人邮箱'
);


create table if not exists admin_bind
(
    user_id     int      not null comment '用户 ID',
    Admin_id    int      not null comment '管理员 ID',
    review      int      not null default 0 comment '管理员是否同意, 1:通过， -1：等待，其他（0）：不通过, 2: 已解除',
    review_time datetime not null comment '申请时间',
    bind_time   datetime comment '通过申请时间'
);

create table if not exists family
(
    family_id   int          not null comment '家庭 ID',
    family_name varchar(255) not null comment '家庭名称',
    user_id     int          not null comment '创建家庭的用户 ID',
    create_time datetime     not null comment '创建时间',

    is_delete   boolean      not null default false comment '是否已删除，false：否， true：是'
);

create table if not exists family_details
(
    family_id       int      not null comment '家庭 ID',
    user_id         int      not null comment '加入家庭人员 ID， 创建人必在',
    invitation      int comment '邀请人 ID，创建人没有邀请人',
    join_time       datetime not null comment '加入时间',
    personnel_type  int      not null comment '家庭人员类型（0：创建人，1：监护人，2：被监护人）',
    invitation_code varchar(8) comment '用户生成的家庭邀请码',

    is_delete       boolean  not null default false comment '是否已删除，false：否， true：是'
);


create table if not exists health_information
(
    id                      int          not null comment '身体信息 ID',
    user_id                 int          not null comment '该条记录的用户 ID',
    height                  double       not null comment '用户身高',
    weight                  double       not null comment '用户体重',
    diastolic_pressure      double       not null comment '舒张压',
    systolic_blood_pressure double       not null comment '收缩压',
    blood_sugar             double       not null comment '血糖',
    heart_rate              int          not null comment '心率',
    blood_oxygen            double       not null comment '血氧饱和度',
    bmi                     double       not null comment 'BMI',
    sleep_time              double       not null comment '睡眠时常',
    sleep_quality           varchar(255) not null comment '睡眠质量',

    symptoms                json         not null comment '症状',
    is_medication_taken     boolean      not null comment '是否服药',
    id_fasting              boolean      not null comment '是否空腹测量',

    source                  int          not null comment '填写人 ID',
    remark                  text comment '备注',
    record_time             datetime comment '记录时间',
    update_time             datetime comment '更新时间',

    is_delete               boolean      not null default false comment '是否已删除，false：否， true：是'
);

create table if not exists information
(
    id         int      not null primary key unique comment '消息 ID',
    title      text comment '消息标题',
    details    text comment '消息详情',
    to_user    int      not null comment '接收的用户 ID',
    send_admin int      not null comment '发送的管理员 ID',

    status     boolean default false comment '消息状态 （已读 & 未读）',
    send_time  datetime not null comment '发送时间'
);

# 备用表

