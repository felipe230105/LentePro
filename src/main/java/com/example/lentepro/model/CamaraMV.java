package com.example.lentepro.model;

/**
 * Clase que representa una cámara fotográfica disponible para arriendo en LentePro.
 * Hereda los atributos y comportamientos base de EquipoMV e implementa la interfaz CalibrableMV.
 */

public class CamaraMV extends EquipoMV implements CalibrableMV {

    private static final int PIXELES_MIN=12;
    private static final int PIXELES_MAX=100;

    private int megaPixeles;
    private String tipo_lente;
    public static String TIPO_EQUIPO = "Camara";

    /**
     * Constructor principal de la clase CamaraMV.
     * Inicializa los atributos heredados mediante la superclase y valida los propios usando sus setters.
     *
     * @param id           Código identificador de la cámara.
     * @param marca        Marca de la cámara.
     * @param modelo       Modelo de la cámara.
     * @param estado       Estado actual del arriendo.
     * @param diasArriendo Cantidad de días de arriendo.
     * @param rut_cliente  RUT del cliente asociado al arriendo.
     * @param megaPixeles  Resolución de la cámara en megapíxeles (entre 12 y 100).
     * @param tipo_lente   Tipo de lente incluido ("Angular", "Retrato" o "Teleobjetivo").
     */

    public CamaraMV(String id, String marca, String modelo, String estado, int diasArriendo, int rut_cliente, int megaPixeles, String tipo_lente) {
        super(id, marca, modelo, estado, diasArriendo, rut_cliente);
        setMegaPixeles(megaPixeles);
        setTipo_lente(tipo_lente);
    }

    /**
     * Obtiene el nombre del tipo de equipo correspondiente a esta clase.
     *
     * @return La cadena constante "Camara".
     */

    public String getTipoEquipo() {
        return TIPO_EQUIPO;
    }

    /**
     * Obtiene la resolución de la cámara en megapíxeles.
     *
     * @return Cantidad de megapíxeles.
     */

    public int getMegaPixeles() {
        return megaPixeles;
    }

    /**
     * Asigna la resolución de la cámara validando que se encuentre dentro del rango
     * permitido por las constantes PIXELES_MIN (12) y PIXELES_MAX (100).
     *
     * @param megaPixeles Resolución en megapíxeles.
     * @throws IllegalArgumentException Si el valor es menor a 12 o mayor a 100.
     */

    public void setMegaPixeles(int megaPixeles) {
        if (megaPixeles < PIXELES_MIN || megaPixeles > PIXELES_MAX) {
            throw new IllegalArgumentException("Los mega pixeles deben estar entre 12 a 100");
        }
        this.megaPixeles = megaPixeles;
    }

    /**
     * Obtiene el tipo de lente asignado a la cámara.
     *
     * @return El tipo de lente.
     */

    public String getTipo_lente() {
        return tipo_lente;
    }

    /**
     * Asigna el tipo de lente validando que no sea nulo ni vacío y que corresponda
     * a una de las opciones válidas ("Angular", "Retrato" o "Teleobjetivo").
     *
     * @param tipo_lente Tipo de lente de la cámara.
     * @throws IllegalArgumentException Si el lente es nulo, vacío o no coincide con los valores permitidos.
     */

    public void setTipo_lente(String tipo_lente) {
        if (tipo_lente == null || tipo_lente.isEmpty() || tipo_lente.length() ==0) {
            throw new IllegalArgumentException("El tipo de lente no puede ser vacio");
        }else if (!tipo_lente.equals("Angular")
                  && !tipo_lente.equals("Retrato")
                  && !tipo_lente.equals("Teleobjetivo")) {
            throw new IllegalArgumentException("El tipo de lente debe ser angular, retrato o teleobjetivo");
        }
        this.tipo_lente = tipo_lente;
    }

    /**
     * Calcula el costo total del arriendo de la cámara a razón de $20.000 por día,
     * sumando un cargo fijo adicional de $5.000 si incluye lente teleobjetivo.
     *
     * @return El costo total del arriendo en pesos.
     */

    @Override
    public int calcularCostoTotal() {
        int total = this.diasArriendo * 20000;
        if (this.tipo_lente != null && this.tipo_lente.equalsIgnoreCase("teleobjetivo")) {
            total += 5000;
        }
        return total;

    }

    /**
     * Ejecuta la calibración del sensor de la cámara, implementando el contrato de CalibrableMV.
     *
     * @return Mensaje de confirmación con la marca, modelo y megapíxeles de la cámara calibrada.
     */

    @Override
    public String calibrarSensor() {
        return "Sensor de la cámara " + this.marca + " " + this.modelo +
                " (" + this.megaPixeles + " MP) calibrado correctamente.";
    }
}
