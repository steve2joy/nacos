# Nacos 3.1.1 PostgreSQL 适配方案

## Summary

- 目标是在不改变现有模块职责、默认行为和整体代码结构的前提下，为 fork 的 Nacos 3.1.1 增加 PostgreSQL 16+ 外置库支持。
- 平台选择继续以 `spring.sql.init.platform` 为准，支持空值、`mysql`、`postgresql`；空值和 `derby` 仍保持嵌入式存储逻辑，`mysql` 行为不变。
- 适配范围按“全链路”执行，覆盖 `config`、`core namespace`、容量管理、默认鉴权插件、外置数据源运行时检查、发行脚本和配置示例。
- 以当前 3.1.1 源码为准：`config_info_aggr/ConfigInfoAggrMapper` 已不存在，本次明确排除；`ConfigMigrateMapper` 保留为虚拟 mapper 键，不新增 `migrate_config` 物理表。
- 实现直接扩展现有 `nacos-datasource-plugin`，不新增新的 datasource reactor 模块；`plugin-default-impl/nacos-default-datasource-plugin/target` 仅视为历史构建产物，不作为源码依据。
- 审核通过后，将此方案落为单独 Markdown 文档，建议路径 `doc/postgresql-adaptation-plan.md`。

## Key Changes

- 平台与依赖接线：
  - 在持久化常量中新增 `POSTGRESQL` 平台常量，并补齐 datasource 常量分支。
  - 在 `nacos-persistence` 增加 PostgreSQL JDBC 依赖。
  - `DatasourcePlatformUtil` 继续保留旧属性 `spring.datasource.platform` 的回退，但文档与示例统一收敛到 `spring.sql.init.platform`。
- 外置数据源配置：
  - `ExternalDataSourceProperties` 改为按平台选择默认驱动，`mysql` 使用 `com.mysql.cj.jdbc.Driver`，`postgresql` 使用 `org.postgresql.Driver`。
  - 若用户显式配置 `db.pool.config.driverClassName`，显式值优先，不覆盖。
  - `bootstrap` 和 `distribution` 的 `application.properties` 注释补充 PostgreSQL 示例 URL、用户名、密码写法。
- 外置数据源运行时行为：
  - `ExternalDataSourceServiceImpl.checkMasterWritable()` 改为按平台执行检查。
  - MySQL 继续使用 `SELECT @@read_only`。
  - PostgreSQL 使用 `SELECT pg_is_in_recovery()`；结果为 `false` 视为可写主库，`true` 视为只读从库。
  - 现有通用健康检查 SQL 和主库探测写入逻辑保持不变。
- datasource SPI 扩展：
  - 在现有 `plugin/datasource` 中新增 `AbstractMapperByPostgresql` 和 PostgreSQL trusted function 映射。
  - 新增 PostgreSQL 实现类，覆盖当前源码真实需要的 10 个 mapper：`ConfigInfoMapper`、`ConfigInfoBetaMapper`、`ConfigInfoGrayMapper`、`ConfigInfoTagMapper`、`ConfigTagsRelationMapper`、`HistoryConfigInfoMapper`、`TenantInfoMapper`、`TenantCapacityMapper`、`GroupCapacityMapper`、`ConfigMigrateMapper`。
  - 在现有 `META-INF/services/com.alibaba.nacos.plugin.datasource.mapper.Mapper` 中注册全部 PostgreSQL mapper。
  - SQL 策略统一为“默认实现复用 + 仅覆写方言差异点”；分页统一使用 `OFFSET ? ROWS FETCH NEXT ? ROWS ONLY`，参数顺序固定为 `offset, pageSize`，与现有 Derby 语义对齐。
  - 时间函数统一映射为 `CURRENT_TIMESTAMP`，不引入数据库扩展函数。
- 默认鉴权插件适配：
  - 在 auth 分页处理层新增 `PostgresqlPageHandlerAdapter`，注册到 `PageHandlerAdapterFactory`。
  - `AuthExternalPaginationHelperImpl` 继续按 `dataSourceType` 自动选择分页适配器。
  - 鉴权的增删改查 SQL 维持通用实现，仅分页语法按 PostgreSQL 适配。
- 脚本与发版物：
  - 新增 `postgresql-schema.sql` 到 `config` 资源和 `distribution/conf`。
  - 脚本只包含当前 3.1.1 外置库真实需要的物理表：`config_info`、`config_info_beta`、`config_info_gray`、`config_info_tag`、`config_tags_relation`、`his_config_info`、`tenant_info`、`tenant_capacity`、`group_capacity`、`users`、`roles`、`permissions`。
  - DDL 只使用 PostgreSQL 社区版内建能力，不依赖扩展、插件或专有兼容层。
  - 不新增新的外置库自动建表流程，继续沿用“脚本随包提供、外置库人工初始化”的现有行为。

## Public Interfaces

- 配置项新增合法值：`spring.sql.init.platform=postgresql`。
- 外置库连接示例新增 PostgreSQL 形式：`db.url.0=jdbc:postgresql://host:5432/nacos?...`，`db.user`、`db.password` 沿用现有键名。
- Java 对外接口无破坏性变更；新增内容仅为内部平台常量、PG mapper、PG 分页适配器和 PG 脚本资源。

## Test Plan

- `plugin/datasource`：
  - 为 PostgreSQL mapper 补齐单测，断言 `getDataSource()`、关键分页 SQL、分页参数顺序、时间函数映射和 `ConfigMigrateMapper` 的 PG 方言 SQL。
- `persistence`：
  - 扩展 `ExternalDataSourcePropertiesTest`，覆盖 PostgreSQL 默认驱动选择和显式驱动覆盖。
  - 扩展 `DatasourceConfigurationTest`，覆盖 `spring.sql.init.platform=postgresql` 时外置库存储判定。
  - 扩展 `ExternalDataSourceServiceImplTest`，覆盖 `pg_is_in_recovery()` 返回 `true/false` 的主从判定。
- 默认鉴权插件：
  - 新增 `PostgresqlPageHandlerAdapter` 单测。
  - 扩展现有 `ExternalUserPersistServiceImplTest`、`ExternalRolePersistServiceImplTest`、`ExternalPermissionPersistServiceImplTest`，验证 `dataSourceType=postgresql` 时分页 SQL 走 PG 适配器。
- `config` / `core`：
  - 至少补一组依赖 `MapperManager` 的 PG 路径测试，覆盖 config 列表查询、namespace 查询、capacity 查询不因分页方言失败。
- 验收场景：
  - 空平台值时嵌入式 Derby 启动与现状一致。
  - `mysql` 配置回归不变。
  - `postgresql` 下完成脚本建表后，配置 CRUD、命名空间 CRUD、容量查询、鉴权列表接口、主库可写判定全部可用。

## Assumptions

- PostgreSQL 支持目标仅限社区版 PostgreSQL 16+ 外置库存储，不覆盖嵌入式模式。
- 本次不引入新模块，不重构现有模块边界，只在现有 `nacos-datasource-plugin`、`nacos-persistence`、默认鉴权插件和脚本资源中扩展。
- `config_info_aggr` 明确排除；`ConfigMigrateMapper` 继续存在，但不对应新增物理表。
- 外置库初始化继续通过发行脚本完成，不在本次改造中新增自动初始化机制。
