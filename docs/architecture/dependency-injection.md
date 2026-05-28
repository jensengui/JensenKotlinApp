# Dependency Injection Architecture

本文档描述 JensenKotlinApp 的依赖注入架构。

## 演进路径

```
Stage 02–10: 手动 DI (AppContainer)
    │
    ▼
Stage 11: Hilt DI (app/di/ Modules)
```

**为什么先手动 DI**：
- 验证 Clean Architecture 层间依赖规则
- 依赖关系显式可见，便于架构评审
- 避免 DI 框架配置复杂度过早引入

**为什么现在引入 Hilt**：
- AppContainer 随模块增多逐步膨胀
- ViewModel 手动 factory 代码重复
- 为测试替换实现和后续环境配置奠定基础

## 模块渗透策略

```
┌─────────────────────────────────────────────────┐
│                      app                         │
│  @HiltAndroidApp, @AndroidEntryPoint            │
│  app/di/ (所有 @Module)                         │
│  ┌──────────────┐  ┌──────────────┐             │
│  │ feature:login│  │feature:home  │ feature:... │
│  │ @HiltVM      │  │ @HiltVM      │             │
│  └──────┬───────┘  └──────┬───────┘             │
│         │                 │                      │
│         │    domain:*     │    ← 零 Hilt         │
│         │    data:*       │    ← 零 Hilt         │
│         │    core:*       │    ← 零 Hilt         │
└─────────┴─────────────────┴──────────────────────┘
```

| 层 | Hilt 渗透 | @Inject | @Module |
|---|---|---|---|
| app | 完全 | @HiltAndroidApp, @AndroidEntryPoint, AppNavViewModel | 7 个 @Module |
| feature | ViewModel | @HiltViewModel | 否 |
| domain | 零 | 否 | 否 |
| data | 零 | 否 | 否 |
| core | 零 | 否 | 否 |

## DI Module 组织

所有 Module 位于 `app/src/main/java/com/example/jensenkotlinapp/di/`：

```
app/src/main/java/com/example/jensenkotlinapp/di/
├── AppConfigModule.kt    ← @Provides AppConfig
├── DatabaseModule.kt     ← @Provides JensenDatabase, ContentDao
├── SecurityModule.kt     ← @Provides SecureTokenStorage (DataStoreTokenStorage)
├── SessionModule.kt      ← @Provides SessionRepository + UseCases (consumes SecureTokenStorage)
├── AuthModule.kt         ← @Provides AuthRepository, LoginUseCase, RefreshTokenUseCase
└── ContentModule.kt      ← @Provides ContentRepository + UseCases
```

### 为什么 Module 放 app 层

1. app 模块是唯一可以依赖所有其他模块的地方
2. feature/domain/data/core 不应知道 DI 框架的存在
3. Module 集中管理，后续测试替换和 flavor 拆分只需修改 app/di

## UseCase / Repository 提供方式

所有 UseCase 和 RepositoryImpl 通过 `@Provides` 在 app/di Module 中构造：

```kotlin
@Provides @Singleton
fun provideLoginUseCase(repo: AuthRepository): LoginUseCase = LoginUseCase(repo)

@Provides @Singleton
fun provideContentRepository(
    appConfig: AppConfig,
    contentDao: ContentDao,
): ContentRepository {
    return when (appConfig.contentRemoteMode) {
        ContentRemoteMode.Fake -> ContentDataSourceFactory.createFakeRepository(contentDao)
        ContentRemoteMode.Retrofit -> {
            // OkHttpClient + Retrofit 仅在 Retrofit 分支内部创建
            ContentDataSourceFactory.createRetrofitRepository(retrofit, contentDao)
        }
    }
}
```

domain/data 模块不使用 `@Inject constructor`，依赖图中断在 app 层，由 app/di Module 桥接。

## ViewModel 注入

| ViewModel | 来源模块 | 注入方式 |
|---|---|---|
| AppNavViewModel | app:navigation | @HiltViewModel + @Inject |
| LoginViewModel | feature:login | @HiltViewModel + @Inject |
| HomeViewModel | feature:home | @HiltViewModel + @Inject constructor() |
| ContentListViewModel | feature:content | @HiltViewModel + @Inject |
| ContentDetailViewModel | feature:content | @HiltViewModel + @Inject(SavedStateHandle, ...) |

所有 Route 使用 `hiltViewModel<T>()` 获取 ViewModel。

## 后续扩展

1. **测试替换**：通过 `@UninstallModules` / `@BindValue` 替换 FakeAuthRepository
2. **环境拆分**：dev/staging/prod flavor 提供不同 NetworkModule
3. **真实 Auth**：替换 AuthModule 中的 FakeAuthRepository → RealAuthRepository
4. **全局 OkHttpClient**：多接口场景抽取到独立 NetworkModule
5. **SavedStateHandle 统一**：其他 ViewModel 如需 navigation arg，遵循 ContentDetailViewModel 模式
