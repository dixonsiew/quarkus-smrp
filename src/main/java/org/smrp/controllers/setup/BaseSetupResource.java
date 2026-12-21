package org.smrp.controllers.setup;

import java.util.HashMap;
import java.util.List;

import org.smrp.Constants;
import org.smrp.dtos.CommonSetupDto;
import org.smrp.dtos.KeywordDto;
import org.smrp.models.CommonSetup;
import org.smrp.models.Pager;
import org.smrp.services.CommonSetupService;
import org.smrp.services.UserService;

import io.quarkus.security.identity.SecurityIdentity;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;


public abstract class BaseSetupResource {
    
    private final SecurityIdentity securityIdentity;
    private final CommonSetupService commonSetupService;
    private final String table;

    @Inject
    UserService userService;

    public BaseSetupResource(SecurityIdentity securityIdentity, CommonSetupService commonSetupService, String table) {
        this.securityIdentity = securityIdentity;
        this.commonSetupService = commonSetupService;
        this.table = table;
    }

    public Uni<List<CommonSetup>> lookupList() {
        // String name = securityIdentity.getPrincipal().getName();
        // Long id = (Long) securityIdentity.getAttribute("id");
        return commonSetupService.findAll(table, 0, 0, "", "");
    }

    public Uni<Response> list(
        Integer page,
        Integer limit,
        String sorts
    ) {
        String sortBy = "code";
        String sortDir = "asc";

        if (sorts != null && !sorts.isEmpty()) {
            String[] lis = sorts.split("\\$");
            String s = lis[0];
            String[] arr = s.split(":");
            sortBy = arr[0];
            sortDir = arr[1];
        }

        final String fsortBy = sortBy;
        final String fsortDir = sortDir;

        return commonSetupService.count(table)
            .flatMap(total -> {
                Pager pg = Pager.from(total, page, limit);
                return commonSetupService.findAll(table, pg.getLowerBound(), pg.getPageSize(), fsortBy, fsortDir)
                    .flatMap(items -> {
                        return Uni.createFrom().item(Response.ok(items)
                            .header(Constants.X_TOTAL_COUNT, total)
                            .header(Constants.X_TOTAL_PAGE, pg.getTotalPages())
                            .build());
                    });
        });
    }

    public Uni<Response> searchList(
        @Valid KeywordDto data,
        Integer page,
        Integer limit,
        String sorts
    ) {
        String sortBy = "code";
        String sortDir = "asc";

        if (sorts != null && !sorts.isEmpty()) {
            String[] lis = sorts.split("\\$");
            String s = lis[0];
            String[] arr = s.split(":");
            sortBy = arr[0];
            sortDir = arr[1];
        }

        final String key = String.format("%%%s%%", data.getKeyword());
        final String fsortBy = sortBy;
        final String fsortDir = sortDir;

        return commonSetupService.countByKeyword(key, table)
            .flatMap(total -> {
                Pager pg = Pager.from(total, page, limit);
                return commonSetupService.findByKeyword(key, pg.getLowerBound(), pg.getPageSize(), fsortBy, fsortDir, table)
                    .flatMap(items -> {
                        return Uni.createFrom().item(Response.ok(items)
                            .header(Constants.X_TOTAL_COUNT, total)
                            .header(Constants.X_TOTAL_PAGE, pg.getTotalPages())
                            .build());
                    });
            });
    }

    public Uni<Response> create(@Valid CommonSetupDto data) {
        String username = securityIdentity.getPrincipal().getName();
        return userService.findByUsername(username)
            .flatMap(user -> {
                Long userId = user.getId();
                CommonSetup o = new CommonSetup();
                o.setCode(data.code());
                o.setDesc(data.desc());
                o.setRef(data.ref());
                o.setCreatedBy(userId);
                return commonSetupService.save(o, table)
                    .flatMap(x -> {
                        HashMap<String, Object> mx = new HashMap<>();
                        mx.put("success", 1);
                        return Uni.createFrom().item(Response.ok(mx).build());
                    });
            });
    }

    public Uni<CommonSetup> edit(Long id) {
        return commonSetupService.findById(id, table)
            .flatMap(item -> {
                if (item == null) {
                    return Uni.createFrom().failure(new NotFoundException("Record not found"));
                }
                return Uni.createFrom().item(item);
            });
    }

    public Uni<Response> update(Long id, @Valid CommonSetupDto data) {
        String username = securityIdentity.getPrincipal().getName();
        return userService.findByUsername(username)
            .flatMap(user -> {
                Long userId = user.getId();
                return commonSetupService.findById(id, table)
                    .flatMap(item -> {
                        if (item == null) {
                            return Uni.createFrom().failure(new NotFoundException("Record not found"));
                        }

                        item.setCode(data.code());
                        item.setDesc(data.desc());
                        item.setRef(data.ref());
                        item.setModifiedBy(userId);
                        return commonSetupService.update(item, table)
                            .flatMap(x -> {
                                HashMap<String, Object> mx = new HashMap<>();
                                mx.put("success", 1);
                                return Uni.createFrom().item(Response.ok(mx).build());
                            });
                    });
            });
    }

    public Uni<Response> delete(Long id) {
        String username = securityIdentity.getPrincipal().getName();
        return userService.findByUsername(username)
            .flatMap(user -> {
                Long userId = user.getId();
                return commonSetupService.deleteById(id, userId, table)
                    .flatMap(x -> {
                        HashMap<String, Object> mx = new HashMap<>();
                        mx.put("success", 1);
                        return Uni.createFrom().item(Response.ok(mx).build());
                    });
            });
    }
}
