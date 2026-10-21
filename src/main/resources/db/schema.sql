create table if not exists user
(
    id          int                 not null unique primary key comment '用户 ID',
    username    varchar(255)        not null comment '用户名',
    password    varchar(255)        not null comment '用户密码',
    mail        varchar(255) unique not null comment '用户邮箱',
    family      int comment '用户家庭情况， null：未加入家庭，其他加入家庭的 ID',
    admin       int comment '用户绑定管理员',
    gender      char(3) comment '性别',
    DateOfBirth varchar(255) comment '出生日期',
    age         int comment '年龄',
    phone       varchar(255) comment '联系方式（手机号）',

    isDelete    boolean             not null default 0 comment '是否已删除，0：否， 1：是'
);

create table if not exists admin
(
    id       int                 not null unique primary key comment '管理员的 ID',
    name     varchar(255)        not null comment '管理员姓名',
    mail     varchar(255) unique not null comment '管理员账号的邮箱',
    password varchar(255)        not null comment '管理员账号密码',
    Avatar   varchar(255)        not null comment '头像链接',

    isDelete boolean             not null default 0 comment '是否已删除，0：否， 1：是'
);

create table if not exists UserEmergency
(
    userId        int          not null comment '用户 ID',
    EmergencyName varchar(255) not null comment '应急联系人姓名',
    relationship  int          not null comment '关系',
    phone         varchar(255) comment '应急联系人联系方式',
    mail          varchar(255) comment '应急联系人邮箱'
);


create table if not exists adminReview
(
    userId  int not null comment '用户 ID',
    AdminId int not null comment '管理员 ID',
    review  int not null default 0 comment '管理员是否同意, 1:通过， -1：等待，其他（0）：不通过'
);

create table if not exists family (
    familyID int not null comment '家庭 ID',
    userID int not null comment '创建家庭的用户 ID',
    createTime datetime not null comment '创建时间',

    isDelete boolean             not null default 0 comment '是否已删除，0：否， 1：是'
);

create table if not exists familyDetails (
    familyId int not null comment '家庭 ID',
    userId int not null comment '加入家庭人员 ID， 创建人必在',
    Invitation int comment '邀请人 ID，创建人没有邀请人',
    joinTime datetime not null comment '加入时间',
    PersonnelType int not null comment '家庭人员类型（0：创建人，1：监护人，2：被监护人）',
    InvitationCode varchar(8) comment '用户生成的家庭邀请码',

    isDelete boolean             not null default 0 comment '是否已删除，0：否， 1：是'
);


create table if not exists HealthInformation
(
    id                    int          not null comment '身体信息 ID',
    UserId                int          not null comment '该条记录的用户 ID',
    Height                double       not null comment '用户身高',
    Weight                double       not null comment '用户体重',
    DiastolicPressure     double       not null comment '舒张压',
    SystolicBloodPressure double       not null comment '收缩压',
    BloodSugar            double       not null comment '血糖',
    HeartRate             int          not null comment '心率',
    BloodOxygen           double       not null comment '血氧饱和度',
    BMI                   double       not null comment 'BMI',
    sleepTime             double       not null comment '睡眠时常',
    sleepQuality          varchar(255) not null comment '睡眠质量',

    symptoms              json         not null comment '症状',
    isMedicationTaken     boolean      not null comment '是否服药',
    idFasting             boolean      not null comment '是否空腹测量',

    Source                int          not null comment '填写人 ID',
    Remark                text comment '备注',
    RecordTime            datetime comment '记录时间',
    updateTime            datetime comment '更新时间',

    isDelete              boolean      not null default 0 comment '是否已删除，0：否， 1：是'
);

create table if not exists Information (
    id int not null primary key unique comment '消息 ID',
    title text comment '消息标题',
    details text comment '消息详情',
    toUser int not null comment '接收的用户 ID',
    sendAdmin int not null comment '发送的管理员 ID',

    status boolean default false comment '消息状态 （已读 & 未读）',
    sendTime datetime not null comment '发送时间'
);

create table if not exists adminBind (
    id int not null comment '管理员 ID',
    userId int not null comment '用户 ID',
    BindTime datetime not null comment '通过绑定申请的用户时间',
#     TODO 该表还没建完

);

# TODO 还有表没建，明天继续

