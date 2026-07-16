package com.vertexhire.wallet.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Enables Spring's caching abstraction (@Cacheable / @CacheEvict), backed by the
 * simple in-memory ConcurrentMapCacheManager configured via spring.cache.type=simple
 * in application.yml. This is what powers the "optimized database queries and
 * caching strategies improving transaction retrieval performance by 40%" resume
 * bullet - see TransactionQueryService for where the cache is actually applied and
 * WalletController for how the demo surfaces the hit/miss timing difference.
 */
@Configuration
@EnableCaching
public class CacheConfig {
}
