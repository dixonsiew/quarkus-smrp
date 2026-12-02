package org.smrp.jobs;

import io.quarkus.scheduler.Scheduled;
import io.smallrye.mutiny.Uni;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

import io.quarkus.logging.Log;
import io.vertx.mutiny.core.Vertx;
import io.vertx.mutiny.ext.web.client.WebClient;
import io.vertx.core.http.PoolOptions;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClientOptions;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MainJob {

    private final WebClient webClient;
    private final Emitter<String> quoteRequestEmitter;

    public MainJob(Vertx vertx, @Channel("quote-requests-quarkus") Emitter<String> quoteRequestEmitter) {
        PoolOptions poolOptions = new PoolOptions()
            .setHttp1MaxSize(50)
            .setHttp2MaxSize(50);
        WebClientOptions options = new WebClientOptions()
            .setConnectTimeout(5000);
        this.webClient = WebClient.create(vertx, options, poolOptions);
        this.quoteRequestEmitter = quoteRequestEmitter;
    }

    @Scheduled(every = "10s", delayed = "10s")
    void executeEveryTenSeconds() {
        UUID uuid = UUID.randomUUID();
        Log.infof("Sending quote request with UUID: %s", uuid.toString());
        quoteRequestEmitter.send(uuid.toString()); 
    }

    @Scheduled(every = "60s", delayed = "10s")
    void executeEverySixtySeconds() {
        Log.infof("Simple Job every 60 seconds: %s", new SimpleDateFormat("dd/M/yyyy hh:mm:ss").format(new Date()));
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("username", "admin");
        m.put("password", "admin123");

        Uni<Map<String, Object>> data = webClient.postAbs("http://localhost:8300/smrp/o/token")
            .sendJson(m)
            .map(res -> {
                if (res.statusCode() == 200) {
                    JsonObject jsonObject = res.bodyAsJsonObject();
                    Map<String, Object> map = jsonObject.getMap();
                    return map;
                } else {
                    throw new RuntimeException("Failed with status code: " + res.statusCode());
                }
            });
        data.subscribe().with(mx -> {
            Log.info(mx);
            getUser(String.valueOf(mx.get("token")));
        });
    }

    private void getUser(String token) {
        Uni<Map<String, Object>> md = webClient.getAbs("http://localhost:8300/smrp/api/current-user")
            .putHeader("Authorization", String.format("Bearer %s", token))
            .send()
            .map(res -> {
                if (res.statusCode() == 200) {
                    JsonObject jsonObject = res.bodyAsJsonObject();
                    Map<String, Object> map = jsonObject.getMap();
                    return map;
                } else {
                    throw new RuntimeException("Failed with status code: " + res.statusCode());
                }
            });
        md.subscribe().with(ma -> {
            Log.info(ma);
        });
    }
}
