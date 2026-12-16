package no.nav.folketrygdloven.kalkulus.domene.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.swagger.v3.oas.annotations.Operation;
import no.nav.folketrygdloven.kalkulus.domene.entiteter.del_entiteter.AktørId;
import no.nav.folketrygdloven.kalkulus.domene.entiteter.del_entiteter.KoblingReferanse;
import no.nav.folketrygdloven.kalkulus.domene.entiteter.kobling.KoblingEntitet;
import no.nav.folketrygdloven.kalkulus.domene.kobling.KoblingTjeneste;
import no.nav.folketrygdloven.kalkulus.kodeverk.FagsakYtelseType;
import no.nav.folketrygdloven.kalkulus.response.fordelingsgrunnlag.gui.FordelingGrunnlagDto;
import no.nav.folketrygdloven.kalkulus.web.app.konfig.ApiConfig;
import no.nav.foreldrepenger.kalkulus.kontrakt.request.EnkelSimulerRefusjonRequestDto;
import no.nav.foreldrepenger.kalkulus.kontrakt.request.input.KalkulatorInputDto;
import no.nav.foreldrepenger.kalkulus.kontrakt.typer.Saksnummer;
import no.nav.vedtak.sikkerhet.abac.AbacDataAttributter;
import no.nav.vedtak.sikkerhet.abac.BeskyttetRessurs;
import no.nav.vedtak.sikkerhet.abac.StandardAbacAttributtType;
import no.nav.vedtak.sikkerhet.abac.TilpassetAbacAttributt;
import no.nav.vedtak.sikkerhet.abac.beskyttet.ActionType;

@ExtendWith(MockitoExtension.class)
class SimulerRefusjonRestTjenesteTest {

    @Mock
    private SimulerRefusjonTjeneste simulerRefusjonTjeneste;
    @Mock
    private KoblingTjeneste koblingTjeneste;
    @Mock
    private KalkulatorInputDto kalkulatorInput;

    private final UUID behandlingUuid = UUID.randomUUID();
    private final KoblingReferanse koblingReferanse = new KoblingReferanse(behandlingUuid);
    private final KoblingEntitet kobling = new KoblingEntitet(koblingReferanse, FagsakYtelseType.FORELDREPENGER,
        new no.nav.folketrygdloven.kalkulus.domene.entiteter.del_entiteter.Saksnummer("123"), new AktørId("9999999999999"));
    private EnkelSimulerRefusjonRequestDto request;
    private SimulerRefusjonRestTjeneste tjeneste;

    @BeforeEach
    void setUp() {
        request = new EnkelSimulerRefusjonRequestDto(new Saksnummer("123"), behandlingUuid, kalkulatorInput);
        tjeneste = new SimulerRefusjonRestTjeneste(simulerRefusjonTjeneste, koblingTjeneste);
    }

    @Test
    void skal_registrere_endpoint_med_simuleringsrequest() throws NoSuchMethodException {
        var metode = SimulerRefusjonRestTjeneste.class.getMethod("simulerRefusjon", EnkelSimulerRefusjonRequestDto.class);
        var parameter = metode.getParameters()[0];

        assertThat(new ApiConfig().getClasses()).contains(SimulerRefusjonRestTjeneste.class);
        assertThat(SimulerRefusjonRestTjeneste.class.getAnnotation(Path.class).value()).isEqualTo("/kalkulus/v1");
        assertThat(metode.isAnnotationPresent(POST.class)).isTrue();
        assertThat(metode.getAnnotation(Path.class).value()).isEqualTo("/refusjon/simulering");
        assertThat(parameter.isAnnotationPresent(Valid.class)).isTrue();
        assertThat(parameter.isAnnotationPresent(NotNull.class)).isTrue();
        assertThat(parameter.getAnnotation(TilpassetAbacAttributt.class).supplierClass())
            .isEqualTo(SimulerRefusjonRestTjeneste.SimulerRefusjonRequestAbacSupplier.class);
        assertThat(metode.getAnnotation(BeskyttetRessurs.class).actionType()).isEqualTo(ActionType.READ);
    }

    @Test
    void skal_dokumentere_fordelingsgrunnlag_som_respons() throws NoSuchMethodException {
        var metode = SimulerRefusjonRestTjeneste.class.getMethod("simulerRefusjon", EnkelSimulerRefusjonRequestDto.class);
        var respons = Arrays.stream(metode.getAnnotation(Operation.class).responses())
            .filter(r -> "200".equals(r.responseCode()))
            .findFirst().orElseThrow();

        assertThat(respons.content()).singleElement().satisfies(
            content -> assertThat(content.schema().implementation()).isEqualTo(FordelingGrunnlagDto.class));
    }

    @Test
    void skal_kalle_simulering_for_matchende_saksnummer_og_foreløpig_returnere_501() {
        when(koblingTjeneste.hentKoblingOptional(koblingReferanse)).thenReturn(Optional.of(kobling));

        try (var respons = tjeneste.simulerRefusjon(request)) {
            assertThat(respons.getStatus()).isEqualTo(Response.Status.NOT_IMPLEMENTED.getStatusCode());
            assertThat(respons.hasEntity()).isFalse();
        }
        verify(koblingTjeneste).hentKoblingOptional(koblingReferanse);
        verify(simulerRefusjonTjeneste).simulerRefusjonsvilkår(kobling, kalkulatorInput);
        verifyNoMoreInteractions(koblingTjeneste, simulerRefusjonTjeneste);
    }

    @Test
    void skal_avvise_manglende_kobling_uten_å_simulere() {
        when(koblingTjeneste.hentKoblingOptional(koblingReferanse)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tjeneste.simulerRefusjon(request))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Kan ikke simulere refusjon på en kobling som ikke finnes");

        verifyNoInteractions(simulerRefusjonTjeneste);
    }

    @Test
    void skal_avvise_kobling_på_en_annen_sak_uten_å_simulere() {
        var requestPåAnnenSak = new EnkelSimulerRefusjonRequestDto(new Saksnummer("456"), behandlingUuid, kalkulatorInput);
        when(koblingTjeneste.hentKoblingOptional(koblingReferanse)).thenReturn(Optional.of(kobling));

        assertThatThrownBy(() -> tjeneste.simulerRefusjon(requestPåAnnenSak))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Kobling og saksnummer hører ikke sammen!");

        verifyNoInteractions(simulerRefusjonTjeneste);
    }

    @Test
    void skal_propagere_feil_fra_simuleringen() {
        var feil = new IllegalStateException("Simulering feilet");
        when(koblingTjeneste.hentKoblingOptional(koblingReferanse)).thenReturn(Optional.of(kobling));
        when(simulerRefusjonTjeneste.simulerRefusjonsvilkår(kobling, kalkulatorInput)).thenThrow(feil);

        assertThatThrownBy(() -> tjeneste.simulerRefusjon(request)).isSameAs(feil);
    }

    @Test
    void skal_hente_abac_attributter_fra_simuleringsrequest() {
        var attributter = new SimulerRefusjonRestTjeneste.SimulerRefusjonRequestAbacSupplier().apply(request);

        assertThat(attributter).usingRecursiveComparison().isEqualTo(AbacDataAttributter.opprett()
            .leggTil(StandardAbacAttributtType.BEHANDLING_UUID, behandlingUuid)
            .leggTil(StandardAbacAttributtType.SAKSNUMMER, "123"));
    }
}
