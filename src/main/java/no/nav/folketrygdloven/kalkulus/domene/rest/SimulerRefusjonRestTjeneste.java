package no.nav.folketrygdloven.kalkulus.domene.rest;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import no.nav.folketrygdloven.kalkulus.domene.entiteter.del_entiteter.KoblingReferanse;
import no.nav.folketrygdloven.kalkulus.domene.entiteter.kobling.KoblingEntitet;
import no.nav.folketrygdloven.kalkulus.domene.kobling.KoblingTjeneste;
import no.nav.folketrygdloven.kalkulus.response.fordelingsgrunnlag.gui.FordelingGrunnlagDto;
import no.nav.foreldrepenger.kalkulus.kontrakt.request.EnkelBeregnRequestDto;
import no.nav.foreldrepenger.kalkulus.kontrakt.request.EnkelSimulerRefusjonRequestDto;
import no.nav.vedtak.sikkerhet.abac.AbacDataAttributter;
import no.nav.vedtak.sikkerhet.abac.BeskyttetRessurs;
import no.nav.vedtak.sikkerhet.abac.StandardAbacAttributtType;
import no.nav.vedtak.sikkerhet.abac.TilpassetAbacAttributt;
import no.nav.vedtak.sikkerhet.abac.beskyttet.ActionType;
import no.nav.vedtak.sikkerhet.abac.beskyttet.ResourceType;

import java.util.function.Function;

@Produces(MediaType.APPLICATION_JSON)
@OpenAPIDefinition(tags = @Tag(name = "refusjon"))
@Path("/kalkulus/v1")
@ApplicationScoped
public class SimulerRefusjonRestTjeneste {
    private SimulerRefusjonTjeneste simulerRefusjonTjeneste;
    private KoblingTjeneste koblingTjeneste;

    SimulerRefusjonRestTjeneste() {
        // CDI
    }

    @Inject
    public SimulerRefusjonRestTjeneste(SimulerRefusjonTjeneste simulerRefusjonTjeneste,
                                       KoblingTjeneste koblingTjeneste) {
        this.simulerRefusjonTjeneste = simulerRefusjonTjeneste;
        this.koblingTjeneste = koblingTjeneste;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/refusjon/simulering")
    @Operation(summary = "Simuler refusjon uten å lagre grunnlag", tags = "refusjon", responses = {
        @ApiResponse(responseCode = "200", description = "Simulert fordelingsgrunnlag som brukes for å vurdere om noen refusjonsvilkår vil bli avslått",
            content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = FordelingGrunnlagDto.class))),
        @ApiResponse(responseCode = "501", description = "Simulering av refusjon er ikke implementert")
    })
    @BeskyttetRessurs(actionType = ActionType.READ, resourceType = ResourceType.FAGSAK, sporingslogg = false)
    @SuppressWarnings("findsecbugs:JAXRS_ENDPOINT")
    public Response simulerRefusjon(
        @TilpassetAbacAttributt(supplierClass = SimulerRefusjonRequestAbacSupplier.class)
        @NotNull @Valid EnkelSimulerRefusjonRequestDto request) {
        var kobling = koblingTjeneste.hentKoblingOptional(new KoblingReferanse(request.behandlingUuid()))
            .orElseThrow(() -> new IllegalStateException("Kan ikke simulere refusjon på en kobling som ikke finnes"));
        if (!kobling.getSaksnummer().getVerdi().equals(request.saksnummer().verdi())) {
            throw new IllegalStateException("Kobling og saksnummer hører ikke sammen!");
        }
        var fordelingsgrunnlagDto = simulerRefusjonTjeneste.simulerRefusjonsvilkår(kobling, request.kalkulatorInput());
        return fordelingsgrunnlagDto.map(Response::ok).orElseGet(Response::noContent).build();
    }

    public static class SimulerRefusjonRequestAbacSupplier implements Function<Object, AbacDataAttributter> {
        @Override
        public AbacDataAttributter apply(Object o) {
            var req = (EnkelSimulerRefusjonRequestDto) o;
            return AbacDataAttributter.opprett()
                .leggTil(StandardAbacAttributtType.BEHANDLING_UUID, req.behandlingUuid())
                .leggTil(StandardAbacAttributtType.SAKSNUMMER, req.saksnummer().verdi());
        }
    }

}
