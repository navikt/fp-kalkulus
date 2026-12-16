package no.nav.folketrygdloven.kalkulus.web.app.konfig;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

import no.nav.folketrygdloven.kalkulus.domene.rest.HentKalkulusRestTjeneste;
import no.nav.folketrygdloven.kalkulus.domene.rest.OperereKalkulusRestTjeneste;
import no.nav.folketrygdloven.kalkulus.domene.rest.SimulerRefusjonRestTjeneste;
import no.nav.vedtak.server.rest.AuthenticationFilter;
import no.nav.vedtak.server.rest.FpRestJacksonFeature;

@ApplicationPath(ApiConfig.API_URI)
public class ApiConfig extends Application {

    public static final String API_URI = "/api";

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();

        //kalkulus rest
        classes.add(OperereKalkulusRestTjeneste.class);
        classes.add(HentKalkulusRestTjeneste.class);
        classes.add(SimulerRefusjonRestTjeneste.class);

        classes.add(AuthenticationFilter.class);

        classes.add(FpRestJacksonFeature.class);
        return Collections.unmodifiableSet(classes);
    }
}
