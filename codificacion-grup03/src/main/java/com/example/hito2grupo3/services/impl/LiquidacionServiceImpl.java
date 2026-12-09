package com.example.hito2grupo3.services.impl;

import com.example.hito2grupo3.configuration.SueldoProperties;
import com.example.hito2grupo3.dto.LiquidacionDTO;
import com.example.hito2grupo3.dto.api.LiquidacionRequestDTO;
import com.example.hito2grupo3.entities.*;
import com.example.hito2grupo3.repositories.FestivalRepository;
import com.example.hito2grupo3.repositories.LiquidacionHaberesRepository;
import com.example.hito2grupo3.repositories.StaffRepository;
import com.example.hito2grupo3.repositories.UnidadVentaRepository;
import com.example.hito2grupo3.services.ILiquidacionService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LiquidacionServiceImpl implements ILiquidacionService {

    private final FestivalRepository festivalRepository;
    private final UnidadVentaRepository unidadVentaRepository;
    private final StaffRepository staffRepository;
    private final LiquidacionHaberesRepository liquidacionHaberesRepository;
    private final SueldoProperties sueldoProperties;

    public LiquidacionServiceImpl(
            FestivalRepository festivalRepository,
            UnidadVentaRepository unidadVentaRepository,
            StaffRepository staffRepository,
            SueldoProperties sueldoProperties) {
        this(festivalRepository, unidadVentaRepository, staffRepository, null, sueldoProperties);
    }

    @Autowired
    public LiquidacionServiceImpl(
            FestivalRepository festivalRepository,
            UnidadVentaRepository unidadVentaRepository,
            StaffRepository staffRepository,
            @Autowired(required = false) LiquidacionHaberesRepository liquidacionHaberesRepository,
            SueldoProperties sueldoProperties) {

        this.festivalRepository = festivalRepository;
        this.unidadVentaRepository = unidadVentaRepository;
        this.staffRepository = staffRepository;
        this.liquidacionHaberesRepository = liquidacionHaberesRepository;
        this.sueldoProperties = sueldoProperties;
    }

    /**
     * Obtiene la vista previa del personal de la unidad a cargo del responsable.
     * No persiste liquidaciones.
     */
    @Override
    @Transactional(readOnly = true)
    public ResultadoLiquidacion liquidar(String emailResponsable, Long festivalId) {

        Festival festival = buscarFestival(festivalId);
        UnidadVenta unidad = buscarUnidadDelResponsable(emailResponsable);

        return calcularLiquidacion(unidad, festival, festival.getFechaInicio(), festival.getFechaFin());
    }

    /**
     * Obtiene la vista previa del personal de una unidad determinada.
     * No persiste liquidaciones.
     */
    @Override
    @Transactional(readOnly = true)
    public ResultadoLiquidacion liquidarPorUnidad(Long unidadId, Long festivalId) {

        Festival festival = buscarFestival(festivalId);

        UnidadVenta unidad = unidadVentaRepository.findById(unidadId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La unidad de venta seleccionada no existe."));

        return calcularLiquidacion(unidad, festival, festival.getFechaInicio(), festival.getFechaFin());
    }

    /**
     * Liquida el personal de una unidad para un rango de fechas determinado dentro
     * del festival.
     */
    @Override
    @Transactional(readOnly = true)
    public ResultadoLiquidacion liquidarPorUnidadEntreFechas(
            Long unidadId,
            Long festivalId,
            LocalDate fechaDesde,
            LocalDate fechaHasta) {

        Festival festival = buscarFestival(festivalId);

        UnidadVenta unidad = unidadVentaRepository.findById(unidadId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La unidad de venta seleccionada no existe."));

        LocalDate desde = fechaDesde != null ? fechaDesde : festival.getFechaInicio();
        LocalDate hasta = fechaHasta != null ? fechaHasta : festival.getFechaFin();
        validarPeriodo(festival, desde, hasta);

        return calcularLiquidacion(unidad, festival, desde, hasta);
    }

    /**
     * Sobrecarga de conveniencia para calcular la liquidación completa del
     * festival.
     */
    private ResultadoLiquidacion calcularLiquidacion(
            UnidadVenta unidad,
            Festival festival) {

        return calcularLiquidacion(
                unidad,
                festival,
                festival.getFechaInicio(),
                festival.getFechaFin());
    }

    /**
     * Calcula la vista previa del personal de una unidad para el rango indicado.
     * Cuando se consulta el festival completo, conserva el cálculo oficial y la
     * distribución mensual. Para un rango parcial, distribuye proporcionalmente
     * los importes calculados para el festival completo.
     */
    private ResultadoLiquidacion calcularLiquidacion(
            UnidadVenta unidad,
            Festival festival,
            LocalDate desde,
            LocalDate hasta) {

        long dias = diasDelFestival(desde, hasta);
        Set<LiquidacionDTO> liquidaciones = new LinkedHashSet<>();
        BigDecimal totalGeneral = BigDecimal.ZERO;

        Map<Long, Staff> personalDeUnidad = obtenerPersonalDeUnidad(unidad);

        boolean esFestivalCompleto = desde.equals(festival.getFechaInicio())
                && hasta.equals(festival.getFechaFin());

        for (Staff empleado : personalDeUnidad.values()) {

            if (esFestivalCompleto) {
                // Festival completo: aplica la fórmula de la cátedra y,
                // si supera los 30 días, distribuye el total por mes calendario.
                List<LiquidacionDTO> mensuales = armarLiquidacionesMensuales(
                        empleado, unidad, festival, null);

                for (LiquidacionDTO dto : mensuales) {
                    liquidaciones.add(dto);
                    totalGeneral = totalGeneral.add(dto.total());
                }

            } else {
                // Consulta parcial: no recalcula el festival como si durara
                // solamente el rango consultado; prorratea el total ya calculado.
                LiquidacionDTO dto = armarLiquidacionProporcionalPeriodo(
                        empleado, unidad, festival, desde, hasta);

                if (dto != null) {
                    liquidaciones.add(dto);
                    totalGeneral = totalGeneral.add(dto.total());
                }
            }
        }

        return new ResultadoLiquidacion(
                unidad.getNombreComercial(),
                dias,
                liquidaciones,
                totalGeneral);
    }

    /**
     * Calcula el sueldo correspondiente a un rango de fechas tomando como
     * referencia la distribución mensual del festival completo.
     * Este método es de consulta y no persiste liquidaciones.
     */
    private LiquidacionDTO armarLiquidacionProporcionalPeriodo(
            Staff empleado,
            UnidadVenta unidad,
            Festival festival,
            LocalDate desde,
            LocalDate hasta) {

        List<LiquidacionDTO> liquidacionesFestival = armarLiquidacionesMensuales(empleado, unidad, festival, null);

        if (liquidacionesFestival == null || liquidacionesFestival.isEmpty()) {
            return null;
        }

        BigDecimal totalPeriodo = BigDecimal.ZERO;

        BigDecimal factorTotalFestival = calcularFactorProporcional(
                diasDelFestival(
                        festival.getFechaInicio(),
                        festival.getFechaFin()));

        LiquidacionDTO datosEmpleado = liquidacionesFestival.get(0);

        for (LiquidacionDTO liquidacionMes : liquidacionesFestival) {
            LocalDate inicioMes = liquidacionMes.periodoInicio();
            LocalDate finMes = liquidacionMes.periodoFin();
            long diasMes = liquidacionMes.diasTrabajados();

            if (inicioMes == null || finMes == null || diasMes <= 0) {
                continue;
            }

            // Intersección entre el rango solicitado y el período de liquidación.
            LocalDate inicioTramo = desde.isAfter(inicioMes) ? desde : inicioMes;
            LocalDate finTramo = hasta.isBefore(finMes) ? hasta : finMes;

            if (inicioTramo.isAfter(finTramo)) {
                continue;
            }

            long diasTramo = diasDelFestival(inicioTramo, finTramo);
            BigDecimal proporcion = BigDecimal.valueOf(diasTramo)
                    .divide(BigDecimal.valueOf(diasMes), 8, RoundingMode.HALF_UP);

            BigDecimal importeParcial = liquidacionMes.total()
                    .multiply(proporcion)
                    .setScale(2, RoundingMode.HALF_UP);

            totalPeriodo = totalPeriodo.add(importeParcial);

        }

        if (totalPeriodo.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        long diasConsultados = diasDelFestival(desde, hasta);

        return new LiquidacionDTO(
                datosEmpleado.empleadoId(),
                datosEmpleado.nombreCompleto(),
                datosEmpleado.email(),
                datosEmpleado.dni(),
                datosEmpleado.rol(),
                datosEmpleado.aniosAntiguedad(),
                datosEmpleado.sueldoBase(),
                datosEmpleado.montoAntiguedad(),
                datosEmpleado.plusCategoria(),
                totalPeriodo,
                unidad.getId(),
                unidad.getNombreComercial(),
                desde,
                hasta,
                diasConsultados,
                factorTotalFestival);
    }

    /**
     * Vista previa de todas las unidades habilitadas para el festival.
     * Si una persona trabaja en más de una unidad, se genera una liquidación
     * independiente para cada combinación de empleado y unidad.
     */
    @Override
    @Transactional(readOnly = true)
    public ResultadoLiquidacion liquidarTodos(Long festivalId) {

        Festival festival = buscarFestival(festivalId);
        long dias = diasDelFestival(festival.getFechaInicio(), festival.getFechaFin());

        Set<UnidadVenta> unidades = festival.getUnidadesVentaHabilitadas();
        if (unidades == null || unidades.isEmpty()) {
            unidades = new LinkedHashSet<>(unidadVentaRepository.findAll());
        }

        Set<LiquidacionDTO> liquidaciones = new LinkedHashSet<>();
        BigDecimal totalGeneral = BigDecimal.ZERO;

        for (UnidadVenta unidad : unidades) {
            if (unidad == null) {
                continue;
            }

            Map<Long, Staff> personalDeUnidad = obtenerPersonalDeUnidad(unidad);

            for (Staff empleado : personalDeUnidad.values()) {
                List<LiquidacionDTO> mensuales = armarLiquidacionesMensuales(
                        empleado, unidad, festival, null);

                for (LiquidacionDTO dto : mensuales) {
                    liquidaciones.add(dto);
                    totalGeneral = totalGeneral.add(dto.total());
                }
            }
        }

        return new ResultadoLiquidacion(
                "Todas las unidades", dias, liquidaciones, totalGeneral);
    }

    /**
     * Devuelve las liquidaciones del empleado: si ya existen registros persistidos
     * para el festival se retornan; caso contrario se genera la liquidación
     * calculada.
     * La búsqueda de empleado es estricta por email del usuario, sin búsqueda por
     * coincidencia parcial.
     */
    @Override
    @Transactional(readOnly = true)
    public ResultadoLiquidacion liquidarEmpleado(String emailEmpleado, Long festivalId) {

        Festival festival = buscarFestival(festivalId);

        if (emailEmpleado == null || emailEmpleado.isBlank()) {
            throw new IllegalArgumentException("No se recibió un usuario de empleado válido.");
        }
        final String emailLimpio = emailEmpleado.trim();

        Staff empleado = staffRepository.findByUsuario_Email(emailLimpio)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró un empleado asociado al usuario: " + emailLimpio));

        List<LiquidacionHaberes> registros = (liquidacionHaberesRepository != null)
                ? liquidacionHaberesRepository.buscarPorEmpleadoYFestival(empleado.getId(), festival.getId())
                : List.of();

        if (registros != null && !registros.isEmpty()) {
            Set<LiquidacionDTO> liquidaciones = new LinkedHashSet<>();
            Set<String> nombresUnidades = new LinkedHashSet<>();
            BigDecimal totalGeneral = BigDecimal.ZERO;

            String nombreCompleto = (empleado.getNombre() != null ? empleado.getNombre() : "") + " "
                    + (empleado.getApellido() != null ? empleado.getApellido() : "");

            String email = empleado.getUsuario() != null
                    && empleado.getUsuario().getEmail() != null
                            ? empleado.getUsuario().getEmail()
                            : emailLimpio;

            for (LiquidacionHaberes registro : registros) {
                String rol;
                long anios = 0;

                if (empleado instanceof Cocinero cocinero) {
                    rol = cocinero.getCategoriaCocina() != null
                            && cocinero.getCategoriaCocina().getNombre() != null
                                    ? cocinero.getCategoriaCocina().getNombre()
                                    : "Cocinero";
                } else if (empleado instanceof Cajero) {
                    rol = "Cajero";
                    anios = aniosAntiguedad(
                            empleado.getFechaIngreso(), registro.getPeriodoInicio());
                } else {
                    anios = aniosAntiguedad(
                            empleado.getFechaIngreso(), registro.getPeriodoInicio());
                    rol = resolverRolStaff(empleado);
                }

                UnidadVenta unidadRegistro = registro.getUnidadVenta();

                LiquidacionDTO dto = new LiquidacionDTO(
                        empleado.getId(),
                        nombreCompleto.trim(),
                        email,
                        empleado.getDni(),
                        rol,
                        anios,
                        registro.getSueldoBase(),
                        registro.getMontoAntiguedad(),
                        registro.getPlusCategoria(),
                        registro.getMontoCalculado(),
                        unidadRegistro != null ? unidadRegistro.getId() : null,
                        unidadRegistro != null ? unidadRegistro.getNombreComercial() : null,
                        registro.getPeriodoInicio(),
                        registro.getPeriodoFin(),
                        registro.getDiasTrabajados() != null
                                ? registro.getDiasTrabajados()
                                : 0,
                        calcularFactorProporcional(
                                diasDelFestival(
                                        festival.getFechaInicio(),
                                        festival.getFechaFin())),
                        registro.getId());

                liquidaciones.add(dto);
                totalGeneral = totalGeneral.add(registro.getMontoCalculado());

                if (unidadRegistro != null && unidadRegistro.getNombreComercial() != null) {
                    nombresUnidades.add(unidadRegistro.getNombreComercial());
                }
            }

            String unidad = nombresUnidades.isEmpty()
                    ? "Sin liquidaciones registradas"
                    : String.join(", ", nombresUnidades);

            long diasFestival = diasDelFestival(
                    festival.getFechaInicio(), festival.getFechaFin());

            return new ResultadoLiquidacion(
                    unidad, diasFestival, liquidaciones, totalGeneral);
        }

        // Si no hay registros históricos, un empleado inactivo no puede generar
        // una liquidación nueva. Los registros anteriores ya se devolvieron arriba.
        if (!empleado.isActivo()) {
            throw new IllegalArgumentException(
                    "El empleado está dado de baja y no tiene liquidaciones registradas para este festival.");
        }

        // Si no hay registros persistidos (vista previa / cálculo dinámico)
        final Long empId = empleado.getId();
        UnidadVenta unidad = unidadVentaRepository.findAll().stream()
                .filter(u -> (u.getResponsable() != null && Objects.equals(u.getResponsable().getId(), empId))
                        || (u.getStaffAsignado() != null && u.getStaffAsignado().stream()
                                .anyMatch(s -> s != null && Objects.equals(s.getId(), empId))))
                .findFirst()
                .orElse(null);

        String nombreUnidad = unidad != null ? unidad.getNombreComercial() : "Unidad asignada";
        long dias = diasDelFestival(festival.getFechaInicio(), festival.getFechaFin());
        BigDecimal factorProporcional = calcularFactorProporcional(dias);
        BigDecimal sueldoBase = sueldoProperties.baseOrDefault();

        LiquidacionDTO dto = armarLiquidacionEmpleado(
                empleado, festival, sueldoBase, factorProporcional, emailLimpio);

        if (dto == null) {
            throw new IllegalArgumentException("No se pudo generar la liquidación para el empleado.");
        }

        Set<LiquidacionDTO> conjunto = new LinkedHashSet<>();
        conjunto.add(dto);

        return new ResultadoLiquidacion(nombreUnidad, dias, conjunto, dto.total());
    }

    /**
     * Obtiene únicamente el personal activo de una unidad.
     * Evita repetir al responsable si también aparece en la colección de staff
     * asignado.
     */
    private Map<Long, Staff> obtenerPersonalDeUnidad(UnidadVenta unidad) {

        Map<Long, Staff> personal = new LinkedHashMap<>();

        if (unidad == null) {
            return personal;
        }

        // Incorporar al responsable solamente si está activo.
        Staff responsable = unidad.getResponsable();
        if (responsable != null && responsable.isActivo()) {
            personal.put(responsable.getId(), responsable);
        }

        // Incorporar solamente empleados activos.
        if (unidad.getStaffAsignado() != null) {
            for (Staff empleado : unidad.getStaffAsignado()) {
                if (empleado != null && empleado.isActivo()) {
                    personal.putIfAbsent(empleado.getId(), empleado);
                }
            }
        }

        return personal;
    }

    /**
     * Calcula las liquidaciones mensuales de una persona en una unidad.
     * Primero aplica al festival completo la fórmula de la cátedra y luego
     * distribuye el importe entre los períodos de mes calendario. El último
     * período absorbe los centavos de redondeo para conservar el total exacto.
     */
    private List<LiquidacionDTO> armarLiquidacionesMensuales(
            Staff empleado,
            UnidadVenta unidad,
            Festival festival,
            String emailOverride) {

        LocalDate inicioFestival = festival.getFechaInicio();
        LocalDate finFestival = festival.getFechaFin();
        long diasTotales = diasDelFestival(inicioFestival, finFestival);

        BigDecimal factorTotal = calcularFactorProporcional(diasTotales);
        BigDecimal sueldoBase = sueldoProperties.baseOrDefault();

        LiquidacionDTO liquidacionCompleta = armarLiquidacionEmpleado(
                empleado, festival, sueldoBase, factorTotal, emailOverride);

        if (liquidacionCompleta == null) {
            return List.of();
        }

        // Hasta 30 días se conserva una única liquidación por el período completo.
        // La separación mensual se aplica cuando el trabajo supera los 30 días.
        if (diasTotales < 30) {
            LiquidacionDTO unica = new LiquidacionDTO(
                    liquidacionCompleta.empleadoId(),
                    liquidacionCompleta.nombreCompleto(),
                    liquidacionCompleta.email(),
                    liquidacionCompleta.dni(),
                    liquidacionCompleta.rol(),
                    liquidacionCompleta.aniosAntiguedad(),
                    liquidacionCompleta.sueldoBase(),
                    liquidacionCompleta.montoAntiguedad(),
                    liquidacionCompleta.plusCategoria(),
                    liquidacionCompleta.total(),
                    unidad.getId(),
                    unidad.getNombreComercial(),
                    inicioFestival,
                    finFestival,
                    diasTotales,
                    factorTotal);
            return List.of(unica);
        }

        BigDecimal baseLiquidable = liquidacionCompleta.sueldoBase()
                .add(liquidacionCompleta.montoAntiguedad())
                .add(liquidacionCompleta.plusCategoria());

        List<LiquidacionDTO> resultado = new ArrayList<>();
        LocalDate cursor = inicioFestival;
        BigDecimal factorAcumulado = BigDecimal.ZERO;
        BigDecimal totalAcumulado = BigDecimal.ZERO;

        while (!cursor.isAfter(finFestival)) {
            LocalDate finPeriodo = cursor.withDayOfMonth(cursor.lengthOfMonth());
            if (finPeriodo.isAfter(finFestival)) {
                finPeriodo = finFestival;
            }

            long diasPeriodo = diasDelFestival(cursor, finPeriodo);
            boolean esUltimoPeriodo = finPeriodo.equals(finFestival);

            BigDecimal factorPeriodo;
            if (esUltimoPeriodo) {
                factorPeriodo = factorTotal.subtract(factorAcumulado)
                        .setScale(4, RoundingMode.HALF_UP);
            } else {
                factorPeriodo = factorTotal
                        .multiply(BigDecimal.valueOf(diasPeriodo))
                        .divide(BigDecimal.valueOf(diasTotales), 4, RoundingMode.HALF_UP);
            }

            BigDecimal totalPeriodo;
            if (esUltimoPeriodo) {
                totalPeriodo = liquidacionCompleta.total()
                        .subtract(totalAcumulado)
                        .setScale(2, RoundingMode.HALF_UP);
            } else {
                totalPeriodo = baseLiquidable
                        .multiply(factorPeriodo)
                        .setScale(2, RoundingMode.HALF_UP);
            }

            LiquidacionDTO dto = new LiquidacionDTO(
                    liquidacionCompleta.empleadoId(),
                    liquidacionCompleta.nombreCompleto(),
                    liquidacionCompleta.email(),
                    liquidacionCompleta.dni(),
                    liquidacionCompleta.rol(),
                    liquidacionCompleta.aniosAntiguedad(),
                    liquidacionCompleta.sueldoBase(),
                    liquidacionCompleta.montoAntiguedad(),
                    liquidacionCompleta.plusCategoria(),
                    totalPeriodo,
                    unidad.getId(),
                    unidad.getNombreComercial(),
                    cursor,
                    finPeriodo,
                    diasPeriodo,
                    factorTotal);

            resultado.add(dto);
            factorAcumulado = factorAcumulado.add(factorPeriodo);
            totalAcumulado = totalAcumulado.add(totalPeriodo);
            cursor = finPeriodo.plusDays(1);
        }

        return resultado;
    }

    /**
     * Persiste una liquidación mensual una sola vez por empleado, unidad,
     * festival y período calendario.
     */
    private void guardarLiquidacion(
            Staff empleado,
            UnidadVenta unidad,
            Festival festival,
            LiquidacionDTO dto) {

        if (liquidacionHaberesRepository == null) {
            return;
        }

        LocalDate periodoInicio = dto.periodoInicio();
        LocalDate periodoFin = dto.periodoFin();

        if (periodoInicio == null || periodoFin == null) {
            throw new IllegalArgumentException(
                    "La liquidación no tiene un período mensual válido.");
        }

        boolean yaExiste = liquidacionHaberesRepository.existeLiquidacionParaPeriodo(
                empleado.getId(), unidad.getId(), festival.getId(),
                periodoInicio, periodoFin);

        if (yaExiste) {
            return;
        }

        LiquidacionHaberes liquidacion = new LiquidacionHaberes();
        liquidacion.setStaff(empleado);
        liquidacion.setUnidadVenta(unidad);
        liquidacion.setFestival(festival);
        liquidacion.setPeriodoInicio(periodoInicio);
        liquidacion.setPeriodoFin(periodoFin);
        liquidacion.setDiasTrabajados(Math.toIntExact(dto.diasTrabajados()));
        liquidacion.setFechaLiquidacion(LocalDate.now());
        liquidacion.setMontoCalculado(dto.total());
        liquidacion.setSueldoBase(dto.sueldoBase());
        liquidacion.setMontoAntiguedad(dto.montoAntiguedad());
        liquidacion.setPlusCategoria(dto.plusCategoria());
        liquidacion.setFactorAplicado(dto.factorAplicado());

        liquidacionHaberesRepository.save(liquidacion);
    }

    /**
     * Hasta 15 días: 50%.
     * De 16 a 30 días: 100%.
     * Más de 30 días: (int(días / 15) + 1) * 50%.
     * Se conserva exactamente la fórmula indicada por la cátedra.
     */
    private BigDecimal calcularFactorProporcional(long dias) {

        if (dias <= 0) {
            throw new IllegalArgumentException(
                    "La duración del festival debe ser mayor a cero días.");
        }

        BigDecimal cincuentaPorCiento = sueldoProperties.porcentajePorPeriodoOrDefault();

        if (dias <= 15) {
            return cincuentaPorCiento;
        }

        if (dias <= 30) {
            return cincuentaPorCiento.multiply(BigDecimal.valueOf(2));
        }

        long intervalos = (dias / 15) + 1;
        return cincuentaPorCiento.multiply(BigDecimal.valueOf(intervalos));
    }

    /**
     * Calcula el haber de un empleado según su puesto y la duración de referencia.
     * Si el empleado tiene sueldo propio definido mayor a cero, se prioriza sobre
     * el sueldo base por defecto.
     */
    private LiquidacionDTO armarLiquidacionEmpleado(
            Staff staff,
            Festival festival,
            BigDecimal sueldoBaseParam,
            BigDecimal factorProporcional,
            String emailOverride) {

        if (staff == null) {
            return null;
        }

        long anios = 0;
        BigDecimal montoAntiguedad = BigDecimal.ZERO;
        BigDecimal plusCategoria = BigDecimal.ZERO;
        BigDecimal baseLiquidable;
        String rol;

        BigDecimal sueldoMinimo = sueldoProperties.baseOrDefault();
        BigDecimal sueldo = (staff.getSueldo() != null && staff.getSueldo().compareTo(sueldoMinimo) >= 0)
                ? staff.getSueldo()
                : sueldoMinimo;

        if (staff instanceof Cocinero cocinero) {
            plusCategoria = resolverPlusCocina(cocinero);
            rol = cocinero.getCategoriaCocina() != null
                    && cocinero.getCategoriaCocina().getNombre() != null
                            ? cocinero.getCategoriaCocina().getNombre()
                            : "Cocinero";
            baseLiquidable = sueldo.add(plusCategoria);

        } else if (staff instanceof Cajero cajero) {
            anios = aniosAntiguedad(
                    staff.getFechaIngreso(), festival.getFechaInicio());
            montoAntiguedad = sueldoProperties.porAnioAntiguedadOrDefault()
                    .multiply(BigDecimal.valueOf(anios));

            // El plus/adicional del cajero se incorpora a la liquidación.
            // Si el campo está vacío (null), se considera que no tiene plus ($0).
            plusCategoria = cajero.getPlusOadicional() != null
                    ? cajero.getPlusOadicional()
                    : BigDecimal.ZERO;

            rol = "Cajero";
            baseLiquidable = sueldo.add(montoAntiguedad).add(plusCategoria);

        } else {
            // Personal genérico (Staff / Responsable / Empleado que no es Cocinero ni
            // Cajero)
            anios = aniosAntiguedad(
                    staff.getFechaIngreso(), festival.getFechaInicio());
            montoAntiguedad = sueldoProperties.porAnioAntiguedadOrDefault()
                    .multiply(BigDecimal.valueOf(anios));
            plusCategoria = BigDecimal.ZERO;
            baseLiquidable = sueldo.add(montoAntiguedad);
            rol = resolverRolStaff(staff);
        }

        BigDecimal total = baseLiquidable
                .multiply(factorProporcional)
                .setScale(2, RoundingMode.HALF_UP);

        String email = staff.getUsuario() != null
                && staff.getUsuario().getEmail() != null
                        ? staff.getUsuario().getEmail()
                        : (emailOverride != null ? emailOverride : "");

        String nombreCompleto = (staff.getNombre() != null ? staff.getNombre() : "")
                + " " + (staff.getApellido() != null ? staff.getApellido() : "");

        return new LiquidacionDTO(
                staff.getId(), nombreCompleto.trim(), email, staff.getDni(),
                rol, anios, sueldo, montoAntiguedad, plusCategoria, total);
    }

    private String resolverRolStaff(Staff staff) {
        if (staff != null && staff.getUsuario() != null
                && staff.getUsuario().getRol() != null
                && staff.getUsuario().getRol().getNombre() != null) {
            String nomRol = staff.getUsuario().getRol().getNombre().replace("ROLE_", "").trim();
            return switch (nomRol.toUpperCase(Locale.ROOT)) {
                case "RESPONSABLE" -> "Responsable";
                case "ADMIN" -> "Administrador";
                case "CAJERO" -> "Cajero";
                case "COCINERO" -> "Cocinero";
                default -> "Empleado";
            };
        }
        return "Empleado";
    }

    private BigDecimal resolverPlusCocina(Cocinero cocinero) {

        if (cocinero == null) {
            throw new IllegalArgumentException(
                    "No se puede calcular el plus de cocina: el empleado no es válido.");
        }

        CategoriaCocina categoria = cocinero.getCategoriaCocina();
        if (categoria == null) {
            throw new IllegalStateException(
                    "El empleado de Cocina " + cocinero.getNombre() + " "
                            + cocinero.getApellido()
                            + " no tiene una categoría asignada. No se puede calcular su liquidación.");
        }

        String nombreCategoria = categoria.getNombre();
        if (nombreCategoria == null || nombreCategoria.isBlank()) {
            throw new IllegalStateException(
                    "La categoría de cocina del empleado " + cocinero.getNombre() + " "
                            + cocinero.getApellido()
                            + " no tiene un nombre válido. No se puede calcular su liquidación.");
        }

        BigDecimal plusFijo = categoria.getPlusFijo();

        // Prioridad 1: utilizar el plus fijo configurado para la categoría.
        if (plusFijo != null && plusFijo.compareTo(BigDecimal.ZERO) > 0) {
            return plusFijo;
        }

        if (plusFijo != null && plusFijo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                    "La categoría " + nombreCategoria
                            + " tiene un plus fijo negativo. Revisá su configuración.");
        }

        // Prioridad 2: si el plus no está configurado (nulo o cero),
        // resolverlo mediante las propiedades según el nombre de la categoría.
        String nombreNormalizado = nombreCategoria.toLowerCase(Locale.ROOT).trim();

        if (nombreNormalizado.contains("ayudante")) {
            return sueldoProperties.plusCocineroAyudanteOrDefault();
        }

        if (nombreNormalizado.contains("lavaplatos")
                || nombreNormalizado.contains("bachero")) {
            return sueldoProperties.plusLavaplatosOrDefault();
        }

        if (nombreNormalizado.contains("cocinero")) {
            return sueldoProperties.plusCocineroOrDefault();
        }

        // No asignar el plus de Cocinero a categorías desconocidas.
        throw new IllegalStateException(
                "No se pudo determinar el plus para la categoría de cocina: "
                        + nombreCategoria + ". Revisá el plus fijo de la categoría o su nombre.");
    }

    @Override
    public long diasDelFestival(LocalDate inicio, LocalDate fin) {

        if (inicio == null || fin == null || fin.isBefore(inicio)) {
            throw new IllegalArgumentException("El período del festival no es válido.");
        }

        return ChronoUnit.DAYS.between(inicio, fin) + 1;
    }

    @Override
    public long aniosAntiguedad(LocalDate fechaIngreso, LocalDate referencia) {

        if (fechaIngreso == null || referencia == null || fechaIngreso.isAfter(referencia)) {
            return 0;
        }

        return ChronoUnit.YEARS.between(fechaIngreso, referencia);
    }

    @Override
    @Transactional(readOnly = true)
    public Festival resolverFestivalPorDefecto(Long festivalId) {

        if (festivalId != null) {
            Festival festival = festivalRepository.findById(festivalId).orElse(null);
            if (festival != null) {
                return festival;
            }
        }

        List<Festival> festivales = festivalRepository.findAll();
        return festivales.stream()
                .filter(f -> f.getNombre() != null
                        && "Epicentro Gourmet 2026".equalsIgnoreCase(f.getNombre()))
                .findFirst()
                .orElseGet(() -> festivales.stream().findFirst().orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Festival> listarFestivales() {
        return festivalRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnidadVenta> listarTodasLasUnidades() {
        return unidadVentaRepository.findAll();
    }

    private void validarPeriodo(Festival festival, LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new IllegalArgumentException("El período consultado no es válido.");
        }
        if (desde.isBefore(festival.getFechaInicio()) || hasta.isAfter(festival.getFechaFin())) {
            throw new IllegalArgumentException("El período consultado debe estar dentro del festival.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResultadoLiquidacion liquidarSegunRol(
            String email,
            Long festivalId,
            Long unidadId,
            String codigo,
            boolean esAdmin,
            boolean esResponsable) {

        boolean esEmpleado = !esAdmin && !esResponsable;

        if (esEmpleado) {
            return liquidarEmpleado(email, festivalId);
        }

        if (esAdmin) {
            if (unidadId != null && unidadId > 0) {
                return liquidarPorUnidad(unidadId, festivalId);
            }
            return liquidarTodos(festivalId);
        }

        UnidadVenta unidadResponsable = buscarUnidadDelResponsable(email);

        if (unidadId != null && unidadId > 0
                && !Objects.equals(unidadResponsable.getId(), unidadId)) {
            throw new IllegalArgumentException(
                    "No tenés permiso para consultar otra unidad de venta.");
        }

        if (codigo != null && !codigo.isBlank()
                && (unidadResponsable.getCodigo() == null
                        || !codigo.trim().equalsIgnoreCase(unidadResponsable.getCodigo()))) {
            throw new IllegalArgumentException(
                    "El código indicado no corresponde a tu unidad de venta.");
        }

        return liquidarPorUnidad(unidadResponsable.getId(), festivalId);
    }

    @Override
    @Transactional(readOnly = true)
    public ResultadoLiquidacion consultarLiquidacionesRegistradasSegunRol(
            String email,
            Long festivalId,
            Long unidadId,
            String codigo,
            boolean esAdmin,
            boolean esResponsable) {

        if (!esAdmin && !esResponsable) {
            throw new IllegalArgumentException(
                    "No tenés permiso para consultar estas liquidaciones.");
        }

        Festival festival = buscarFestival(festivalId);

        List<LiquidacionHaberes> registros;
        String nombreUnidad;

        if (esAdmin) {

            if (unidadId != null && unidadId > 0) {

                UnidadVenta unidad = unidadVentaRepository.findById(unidadId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "La unidad de venta seleccionada no existe."));

                registros = liquidacionHaberesRepository.buscarPorFestivalYUnidad(
                        festivalId, unidad.getId());

                nombreUnidad = unidad.getNombreComercial();

            } else {

                registros = liquidacionHaberesRepository.buscarPorFestival(
                        festivalId);

                nombreUnidad = "Todas las unidades";
            }

        } else {

            UnidadVenta unidad = buscarUnidadDelResponsable(email);

            if (unidadId != null && unidadId > 0
                    && !Objects.equals(unidad.getId(), unidadId)) {
                throw new IllegalArgumentException(
                        "No tenés permiso para consultar otra unidad de venta.");
            }

            if (codigo != null && !codigo.isBlank()
                    && (unidad.getCodigo() == null
                            || !codigo.trim().equalsIgnoreCase(unidad.getCodigo()))) {
                throw new IllegalArgumentException(
                        "El código indicado no corresponde a tu unidad de venta.");
            }

            registros = liquidacionHaberesRepository.buscarPorFestivalYUnidad(
                    festivalId, unidad.getId());

            nombreUnidad = unidad.getNombreComercial();
        }

        Set<LiquidacionDTO> liquidaciones = new LinkedHashSet<>();
        BigDecimal totalGeneral = BigDecimal.ZERO;

        for (LiquidacionHaberes registro : registros) {

            Staff empleado = registro.getStaff();

            if (empleado == null) {
                continue;
            }

            String rol;
            long anios = 0;

            if (empleado instanceof Cocinero cocinero) {

                rol = cocinero.getCategoriaCocina() != null
                        && cocinero.getCategoriaCocina().getNombre() != null
                                ? cocinero.getCategoriaCocina().getNombre()
                                : "Cocinero";

            } else if (empleado instanceof Cajero) {

                rol = "Cajero";

                anios = aniosAntiguedad(
                        empleado.getFechaIngreso(),
                        registro.getPeriodoInicio());

            } else {
                anios = aniosAntiguedad(
                        empleado.getFechaIngreso(),
                        registro.getPeriodoInicio());
                rol = resolverRolStaff(empleado);
            }

            UnidadVenta unidadRegistro = registro.getUnidadVenta();

            String nombreCompleto = (empleado.getNombre() != null ? empleado.getNombre() : "")
                    + " "
                    + (empleado.getApellido() != null ? empleado.getApellido() : "");

            String emailEmpleado = empleado.getUsuario() != null
                    ? empleado.getUsuario().getEmail()
                    : "";

            BigDecimal sueldoBase = registro.getSueldoBase() != null
                    ? registro.getSueldoBase()
                    : BigDecimal.ZERO;

            BigDecimal montoAntiguedad = registro.getMontoAntiguedad() != null
                    ? registro.getMontoAntiguedad()
                    : BigDecimal.ZERO;

            BigDecimal plusCategoria = registro.getPlusCategoria() != null
                    ? registro.getPlusCategoria()
                    : BigDecimal.ZERO;

            BigDecimal total = registro.getMontoCalculado() != null
                    ? registro.getMontoCalculado()
                    : BigDecimal.ZERO;

            BigDecimal factor = calcularFactorProporcional(
                    diasDelFestival(
                            festival.getFechaInicio(),
                            festival.getFechaFin()));

            LiquidacionDTO dto = new LiquidacionDTO(
                    empleado.getId(),
                    nombreCompleto.trim(),
                    emailEmpleado,
                    empleado.getDni(),
                    rol,
                    anios,
                    sueldoBase,
                    montoAntiguedad,
                    plusCategoria,
                    total,
                    unidadRegistro != null ? unidadRegistro.getId() : null,
                    unidadRegistro != null
                            ? unidadRegistro.getNombreComercial()
                            : null,
                    registro.getPeriodoInicio(),
                    registro.getPeriodoFin(),
                    registro.getDiasTrabajados() != null
                            ? registro.getDiasTrabajados()
                            : 0,
                    factor,
                    registro.getId());

            liquidaciones.add(dto);
            totalGeneral = totalGeneral.add(total);
        }

        long diasFestival = diasDelFestival(
                festival.getFechaInicio(),
                festival.getFechaFin());

        return new ResultadoLiquidacion(
                nombreUnidad,
                diasFestival,
                liquidaciones,
                totalGeneral);
    }

    /**
     * Persiste explícitamente los registros mensuales de la vista previa.
     * Requiere ADMIN o RESPONSABLE; consultar la pantalla no guarda datos.
     */
    @Override
    @Transactional
    public ResultadoLiquidacion registrarLiquidacionesSegunRol(
            String email,
            Long festivalId,
            Long unidadId,
            String codigo,
            boolean esAdmin,
            boolean esResponsable) {

        if (!esAdmin && !esResponsable) {
            throw new IllegalArgumentException(
                    "No tenés permiso para registrar liquidaciones.");
        }

        ResultadoLiquidacion resultado = liquidarSegunRol(
                email, festivalId, unidadId, codigo, esAdmin, esResponsable);
        Festival festival = buscarFestival(festivalId);

        Set<UnidadVenta> unidadesParaRegistrar = new LinkedHashSet<>();

        if (esAdmin && unidadId != null && unidadId > 0) {
            UnidadVenta unidad = unidadVentaRepository.findById(unidadId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "La unidad de venta seleccionada no existe."));
            unidadesParaRegistrar.add(unidad);
        } else if (esAdmin) {
            Set<UnidadVenta> unidadesFestival = festival.getUnidadesVentaHabilitadas();
            if (unidadesFestival == null || unidadesFestival.isEmpty()) {
                unidadesParaRegistrar.addAll(unidadVentaRepository.findAll());
            } else {
                unidadesParaRegistrar.addAll(unidadesFestival);
            }
        } else {
            unidadesParaRegistrar.add(buscarUnidadDelResponsable(email));
        }

        Map<Long, Staff> personalPorId = new LinkedHashMap<>();
        Map<Long, UnidadVenta> unidadesPorId = new LinkedHashMap<>();

        for (UnidadVenta unidad : unidadesParaRegistrar) {
            if (unidad == null) {
                continue;
            }

            unidadesPorId.put(unidad.getId(), unidad);
            personalPorId.putAll(obtenerPersonalDeUnidad(unidad));
        }

        for (LiquidacionDTO dto : resultado.liquidaciones()) {
            Staff empleado = personalPorId.get(dto.empleadoId());
            UnidadVenta unidad = dto.unidadId() != null
                    ? unidadesPorId.get(dto.unidadId())
                    : null;

            if (empleado == null || unidad == null) {
                throw new IllegalStateException(
                        "No se pudo determinar el empleado o la unidad para registrar "
                                + "la liquidación del empleado " + dto.empleadoId() + ".");
            }

            guardarLiquidacion(empleado, unidad, festival, dto);
        }

        return resultado;
    }

        /** Registra liquidaciones mediante la API, reutilizando el cálculo del servicio existente. */
        @Override
        @Transactional
        public ResultadoLiquidacion registrarLiquidacionesApi(LiquidacionRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Los criterios de liquidación son obligatorios.");
        }
        if (!festivalRepository.existsById(request.getFestivalId())) {
            throw new NoSuchElementException("No existe el festival con id " + request.getFestivalId() + ".");
        }
        if (request.getUnidadVentaId() != null && !unidadVentaRepository.existsById(request.getUnidadVentaId())) {
            throw new NoSuchElementException(
                "No existe la unidad de venta con id " + request.getUnidadVentaId() + ".");
        }

        return registrarLiquidacionesSegunRol(
            normalizarTexto(request.getEmailEmpleado()),
            request.getFestivalId(),
            request.getUnidadVentaId(),
            normalizarTexto(request.getCodigoUnidad()),
            true,
            false);
        }

        /** Devuelve el historial persistido aplicando los filtros opcionales de la API. */
        @Override
        @Transactional(readOnly = true)
        public List<LiquidacionDTO> buscarHistorialFiltrado(
            Long festivalId,
            Long unidadVentaId,
            String email,
            String rol,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            BigDecimal montoMinimo,
            BigDecimal montoMaximo) {

        if (liquidacionHaberesRepository == null) {
            throw new IllegalStateException("El repositorio de liquidaciones no está disponible.");
        }
        if (fechaDesde != null && fechaHasta != null && fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException("La fecha desde no puede ser posterior a la fecha hasta.");
        }
        if (montoMinimo != null && montoMaximo != null && montoMinimo.compareTo(montoMaximo) > 0) {
            throw new IllegalArgumentException("El monto mínimo no puede superar al monto máximo.");
        }
        if (festivalId != null && !festivalRepository.existsById(festivalId)) {
            throw new NoSuchElementException("No existe el festival con id " + festivalId + ".");
        }
        if (unidadVentaId != null && !unidadVentaRepository.existsById(unidadVentaId)) {
            throw new NoSuchElementException("No existe la unidad de venta con id " + unidadVentaId + ".");
        }

        String emailNorm = normalizarFiltro(email);
        String rolNorm = normalizarFiltro(rol);

        return liquidacionHaberesRepository.findAll().stream()
            .filter(liquidacion -> festivalId == null
                || (liquidacion.getFestival() != null
                    && festivalId.equals(liquidacion.getFestival().getId())))
            .filter(liquidacion -> unidadVentaId == null
                || (liquidacion.getUnidadVenta() != null
                    && unidadVentaId.equals(liquidacion.getUnidadVenta().getId())))
            .filter(liquidacion -> fechaDesde == null
                || (liquidacion.getPeriodoFin() != null
                    && !liquidacion.getPeriodoFin().isBefore(fechaDesde)))
            .filter(liquidacion -> fechaHasta == null
                || (liquidacion.getPeriodoInicio() != null
                    && !liquidacion.getPeriodoInicio().isAfter(fechaHasta)))
            .filter(liquidacion -> montoMinimo == null
                || (liquidacion.getMontoCalculado() != null
                    && liquidacion.getMontoCalculado().compareTo(montoMinimo) >= 0))
            .filter(liquidacion -> montoMaximo == null
                || (liquidacion.getMontoCalculado() != null
                    && liquidacion.getMontoCalculado().compareTo(montoMaximo) <= 0))
            .map(this::mapearLiquidacionApi)
            .filter(dto -> emailNorm == null
                || (dto.email() != null && dto.email().toLowerCase(Locale.ROOT).contains(emailNorm)))
            .filter(dto -> rolNorm == null
                || (dto.rol() != null && dto.rol().toLowerCase(Locale.ROOT).equals(rolNorm)))
            .toList();
        }

        private LiquidacionDTO mapearLiquidacionApi(LiquidacionHaberes entidad) {
        Staff staff = entidad.getStaff();
        String rolNombre = staff != null && staff.getUsuario() != null
                && staff.getUsuario().getRol() != null
                && staff.getUsuario().getRol().getNombre() != null
                ? staff.getUsuario().getRol().getNombre().toUpperCase(Locale.ROOT)
                : "";
        String rol = (staff instanceof Cocinero || rolNombre.contains("COCINERO")) ? "Cocinero"
            : (staff instanceof Cajero || rolNombre.contains("CAJERO")) ? "Cajero"
                : rolNombre.contains("RESPONSABLE") ? "Responsable" : "Empleado";
        String email = staff != null && staff.getUsuario() != null ? staff.getUsuario().getEmail() : null;
        String nombre = staff != null ? (staff.getNombre() + " " + staff.getApellido()) : null;
        return new LiquidacionDTO(
            staff != null ? staff.getId() : null,
            nombre,
            email,
            staff != null ? staff.getDni() : null,
            rol,
            0L,
            entidad.getSueldoBase(),
            entidad.getMontoAntiguedad(),
            entidad.getPlusCategoria(),
            entidad.getMontoCalculado(),
            entidad.getUnidadVenta() != null ? entidad.getUnidadVenta().getId() : null,
            entidad.getUnidadVenta() != null ? entidad.getUnidadVenta().getNombreComercial() : null,
            entidad.getPeriodoInicio(),
            entidad.getPeriodoFin(),
            entidad.getDiasTrabajados() != null ? entidad.getDiasTrabajados() : 0L,
            entidad.getFactorAplicado(),
            entidad.getId());
        }

        private String normalizarTexto(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
        }

        private String normalizarFiltro(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim().toLowerCase(Locale.ROOT);
        }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> obtenerModeloRecibo(
            Long liquidacionId,
            String email,
            boolean esAdmin,
            boolean esResponsable) {

        Map<String, Object> modelMap = new LinkedHashMap<>();

        if (liquidacionId == null) {
            throw new IllegalArgumentException(
                    "No se indicó una liquidación válida.");
        }

        if (liquidacionHaberesRepository == null) {
            throw new IllegalStateException(
                    "El repositorio de liquidaciones no se encuentra disponible.");
        }

        // Buscar la liquidación individual registrada.
        LiquidacionHaberes registro = liquidacionHaberesRepository
                .findById(liquidacionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la liquidación solicitada."));

        Staff empleado = registro.getStaff();
        UnidadVenta unidad = registro.getUnidadVenta();
        Festival festival = registro.getFestival();

        if (empleado == null || unidad == null || festival == null) {
            throw new IllegalStateException(
                    "La liquidación tiene datos incompletos.");
        }

        // Verificar los permisos del usuario autenticado.
        if (!esAdmin) {

            if (esResponsable) {

                UnidadVenta unidadResponsable = buscarUnidadDelResponsable(email);

                if (!Objects.equals(
                        unidadResponsable.getId(),
                        unidad.getId())) {

                    throw new IllegalArgumentException(
                            "No tenés permiso para consultar liquidaciones de otra unidad.");
                }

            } else {

                String emailEmpleado = empleado.getUsuario() != null
                        ? empleado.getUsuario().getEmail()
                        : null;

                if (email == null || emailEmpleado == null
                        || !email.equalsIgnoreCase(emailEmpleado)) {

                    throw new IllegalArgumentException(
                            "No tenés permiso para consultar este recibo.");
                }
            }
        }

        // Determinar el puesto y la antigüedad del empleado.
        String rol;
        long aniosAntiguedad = 0;

        if (empleado instanceof Cocinero cocinero) {

            rol = cocinero.getCategoriaCocina() != null
                    && cocinero.getCategoriaCocina().getNombre() != null
                            ? cocinero.getCategoriaCocina().getNombre()
                            : "Cocinero";

        } else if (empleado instanceof Cajero) {

            rol = "Cajero";

            if (empleado.getFechaIngreso() != null
                    && registro.getPeriodoInicio() != null) {

                aniosAntiguedad = aniosAntiguedad(
                        empleado.getFechaIngreso(),
                        registro.getPeriodoInicio());
            }

        } else {
            if (empleado.getFechaIngreso() != null
                    && registro.getPeriodoInicio() != null) {
                aniosAntiguedad = aniosAntiguedad(
                        empleado.getFechaIngreso(),
                        registro.getPeriodoInicio());
            }
            rol = resolverRolStaff(empleado);
        }

        String nombreCompleto = (empleado.getNombre() != null ? empleado.getNombre() : "")
                + " "
                + (empleado.getApellido() != null ? empleado.getApellido() : "");

        String[] partes = nombreCompleto.trim().split(" ", 2);

        String emailEmpleado = empleado.getUsuario() != null
                ? empleado.getUsuario().getEmail()
                : "";

        // Construir el recibo con los datos guardados en la base de datos.
        Map<String, Object> reciboMap = new LinkedHashMap<>();

        reciboMap.put("liquidacionId", registro.getId());
        reciboMap.put("nombre", partes[0]);
        reciboMap.put("apellido", partes.length > 1 ? partes[1] : "");
        reciboMap.put("email", emailEmpleado);
        reciboMap.put("dni", empleado.getDni());
        reciboMap.put("rol", rol);
        reciboMap.put("festival", festival.getNombre());
        reciboMap.put("unidad", unidad.getNombreComercial());
        reciboMap.put(
                "diasFestivalTotal",
                diasDelFestival(festival.getFechaInicio(), festival.getFechaFin()));

        reciboMap.put("diasPeriodo", registro.getDiasTrabajados());
        reciboMap.put("periodoInicio", registro.getPeriodoInicio());
        reciboMap.put("periodoFin", registro.getPeriodoFin());
        reciboMap.put("sueldoBase", registro.getSueldoBase());
        reciboMap.put("plusCategoria", registro.getPlusCategoria());
        reciboMap.put("montoAntiguedad", registro.getMontoAntiguedad());
        reciboMap.put("aniosAntiguedad", aniosAntiguedad);
        reciboMap.put("coeficiente", calcularFactorProporcional(
                diasDelFestival(festival.getFechaInicio(),
                        festival.getFechaFin())));
        reciboMap.put("total", registro.getMontoCalculado());

        reciboMap.put("fechaEmision", LocalDate.now());

        modelMap.put("recibo", reciboMap);
        modelMap.put("liquidacion", registro);
        modelMap.put("festival", festival);
        modelMap.put("unidad", unidad.getNombreComercial());
        modelMap.put("diasFestival", registro.getDiasTrabajados());

        return modelMap;
    }

    private UnidadVenta buscarUnidadDelResponsable(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "No se pudo identificar al responsable autenticado.");
        }

        return unidadVentaRepository.findAll().stream()
                .filter(u -> u.getResponsable() != null
                        && u.getResponsable().getUsuario() != null
                        && u.getResponsable().getUsuario().getEmail() != null
                        && email.equalsIgnoreCase(
                                u.getResponsable().getUsuario().getEmail()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró una unidad asignada al responsable indicado: " + email));
    }

    private Festival buscarFestival(Long festivalId) {
        if (festivalId == null) {
            throw new IllegalArgumentException("Debe seleccionar un festival.");
        }

        return festivalRepository.findById(festivalId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El festival seleccionado no existe."));
    }
}
