package com.fongmi.android.tv.api.loader;

import com.fongmi.android.tv.App;
import com.github.catvod.crawler.Spider;
import com.github.catvod.crawler.SpiderDebug;
import com.github.catvod.crawler.SpiderNull;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PyLoader {

    private final ConcurrentHashMap<String, Spider> spiders;
    private final Object loader;
    private final Method spiderMethod;
    private volatile String recent;

    public PyLoader() {
        spiders = new ConcurrentHashMap<>();
        Object[] created = createLoader();
        loader = created[0];
        spiderMethod = (Method) created[1];
    }

    // 反射加载 chaquo Loader：lite 精简包不打包 chaquo 模块，此处为空实现，避免编译期硬依赖。
    private Object[] createLoader() {
        try {
            Class<?> cls = Class.forName("com.fongmi.chaquo.Loader");
            Object obj = cls.getDeclaredConstructor().newInstance();
            Method m = cls.getMethod("spider", String.class);
            return new Object[]{obj, m};
        } catch (Throwable e) {
            SpiderDebug.log(e);
            return new Object[]{null, null};
        }
    }

    public void clear() {
        spiders.values().forEach(Spider::destroy);
        spiders.clear();
        recent = null;
    }

    public void setRecent(String recent) {
        this.recent = recent;
    }

    public Spider getSpider(String key, String api, String ext) {
        return spiders.computeIfAbsent(key, k -> {
            try {
                if (loader == null || spiderMethod == null) return new SpiderNull();
                Spider spider = (Spider) spiderMethod.invoke(loader, api);
                spider.siteKey = key;
                spider.init(App.get(), ext);
                return spider;
            } catch (Throwable e) {
                SpiderDebug.log(e);
                return new SpiderNull();
            }
        });
    }

    public Object[] proxy(Map<String, String> params) throws Exception {
        if (recent == null) return null;
        Spider spider = spiders.get(recent);
        return spider != null ? spider.proxy(params) : null;
    }
}
