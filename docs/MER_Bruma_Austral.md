# Modelo Entidad-Relación (MER) - Bruma Austral

El esquema está normalizado hasta **Tercera Forma Normal (3FN)**:
- No existen grupos repetitivos ni atributos multivaluados (1FN).
- Todos los atributos no clave dependen completamente de la clave primaria (2FN).
- Los atributos específicos de cada subtipo (`pedidos_grano`, `pedidos_molido`, `pedidos_capsulas`) se separan en tablas hijas con relación 1:1 hacia `pedidos`, evitando columnas nulas y dependencias transitivas (3FN).

```mermaid
erDiagram
    CLIENTES ||--o{ PEDIDOS : "realiza (1 a N)"
    PEDIDOS ||--o| PEDIDOS_GRANO : "es_de_tipo (1 a 0..1)"
    PEDIDOS ||--o| PEDIDOS_MOLIDO : "es_de_tipo (1 a 0..1)"
    PEDIDOS ||--o| PEDIDOS_CAPSULAS : "es_de_tipo (1 a 0..1)"

    CLIENTES {
        varchar(12) rut PK
        varchar(100) nombre_completo
        varchar(9) telefono
        varchar(100) correo
    }

    PEDIDOS {
        varchar(10) codigo PK
        enum tipo_pedido
        varchar(60) nombre_variedad
        enum origen
        int intensidad
        enum estado
        varchar(12) cliente_rut FK
    }

    PEDIDOS_GRANO {
        varchar(10) codigo PK,FK
        int peso_gramos
        enum nivel_tueste
    }

    PEDIDOS_MOLIDO {
        varchar(10) codigo PK,FK
        int cantidad_bolsas
        enum tipo_molienda
    }

    PEDIDOS_CAPSULAS {
        varchar(10) codigo PK,FK
        int cantidad_cajas
        enum compatibilidad
    }
```
