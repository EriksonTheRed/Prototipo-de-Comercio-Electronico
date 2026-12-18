# Prototipo de Comercio Electrónico

Sistema distribuido de comercio electrónico basado en microservicios, desplegado en Azure (AKS, ACR, MySQL PaaS y Azure Files) con Nginx como API Gateway / Frontend y TLS gestionado con Let's Encrypt.

- **Boleta:** 2021630081
- **Materia:** Sistemas Distribuidos
- **Alumno:** Erick Castañeda Mayorga
- **Fecha:** Diciembre 2026

## Arquitectura

```text
Usuario -> Internet -> Ingress Nginx (LoadBalancer + Let's Encrypt)
  |
  v
Nginx Frontend (ClusterIP) <- Azure Files (PV/PVC)
  |
  +-------------------+-------------------+
  |                   |                   |
  v                   v                   v
Usuarios            Artículos           Compras
(ClusterIP)         (ClusterIP)         (ClusterIP)
  |                   |                   |
  v                   v                   v
MySQL PaaS          MySQL PaaS          MySQL PaaS
(bdgu)              (bdga)              (bdgc)
Estructura del Proyecto
|-- backend/
|   |-- ServicioUsuarios/ # Microservicio de gestión de usuarios
|   |-- ServicioArticulos/ # Microservicio de gestión de artículos
|   |__ ServicioCompras/ # Microservicio de gestión de compras
|-- frontend/ # Archivos HTML del front-end
|-- dockerfiles/ # Dockerfiles para cada servicio
|-- manifests/ # Manifiestos de Kubernetes
|   |-- deployments/ # Deployments de cada servicio
|   |-- services/ # Services (ClusterIP y LoadBalancer)
|   |-- storage/ # PV y PVC para Azure Files
|   |__ security/ # Secrets, ClusterIssuer, Certificate
|-- scripts-sql/ # Scripts para crear bases de datos
|__ nginx/ # Configuración de Nginx (API Gateway)
Requisitos Previos
Azure CLI (az)
kubectl v1.36+
Docker Desktop
JDK 25
Cuenta de Azure con suscripción activa
Despliegue

Ver GUÍA-DESPLIEGUE.md para instrucciones detalladas paso a paso.

Resumen rápido
Crear recursos en Azure (MySQL, Storage, ACR, AKS)
Crear bases de datos con scripts-sql/01-crear-bases-de-datos.sql
Compilar microservicios Java
Build y push de imágenes Docker a ACR
Aplicar manifests de Kubernetes
Configurar HTTPS con Let's Encrypt
Verificar despliegue
Endpoints
Servicio Usuarios
GET /ServicioUsuarios/usuarios/login
GET /ServicioUsuarios/usuarios/verifica_acceso
POST /ServicioUsuarios/usuarios/alta_usuario
GET /ServicioUsuarios/usuarios/consulta_usuario
PUT /ServicioUsuarios/usuarios/modifica_usuario
DELETE /ServicioUsuarios/usuarios/borra_usuario
Servicio Artículos
POST /ServicioArticulos/articulos/alta_articulo
GET /ServicioArticulos/articulos/consulta_articulos
Servicio Compras
POST /ServicioCompras/compras/alta_articulo
PUT /ServicioCompras/compras/compra_articulo
GET /ServicioCompras/compras/consulta_carrito
GET /ServicioCompras/compras/consulta_stock
DELETE /ServicioCompras/compras/elimina_articulo_carrito_compra
DELETE /ServicioCompras/compras/elimina_carrito_compra
Requisitos No Funcionales Cumplidos
RNF-1: 3 microservicios en AKS
RNF-2: Nginx como servidor web en contenedor
RNF-4: Acceso desde dispositivo móvil
RNF-5: Comunicación interna por DNS de Kubernetes
RNF-6: Bases de datos separadas por microservicio
RNF-8: PV/PVC para frontend en Azure Files
RNF-9: MySQL PaaS
RNF-12: API Gateway con LoadBalancer
RNF-13: Microservicios como ClusterIP
RNF-15: HTTPS con certificado Let's Encrypt
RNF-16: Validación de entrada (precios/cantidades > 0)
Limpieza de Recursos
az group delete --name t9rg2021630081 --yes --no-wait
Licencia

Proyecto académico - IPN ESCOM 2026
