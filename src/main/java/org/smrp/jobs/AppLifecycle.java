package org.smrp.jobs;

import io.quarkus.runtime.StartupEvent;
import io.quarkus.scheduler.Scheduler;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;


@ApplicationScoped
public class AppLifecycle {

    private final Scheduler scheduler;

    public AppLifecycle(Scheduler scheduler) {
        this.scheduler = scheduler;
    }

    void onStart(@Observes StartupEvent ev) {
        scheduler.resume();
    }
}
