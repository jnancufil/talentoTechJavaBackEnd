// Direcciones de la API
const URL_API = "http://localhost:8080/productos";
const URL_CATEGORIAS = "http://localhost:8080/categorias";
const URL_PEDIDOS = "http://localhost:8080/pedidos";

// Elementos de la página
const lista = document.getElementById("lista");
const mensaje = document.getElementById("mensaje");
const formulario = document.getElementById("formulario");
const tituloFormulario = document.getElementById("titulo-formulario");
const botonCancelar = document.getElementById("btn-cancelar");
const filtroCategoria = document.getElementById("filtro-categoria");
const campoId = document.getElementById("id");
const campoNombre = document.getElementById("nombre");
const campoPrecio = document.getElementById("precio");
const campoStock = document.getElementById("stock");
const campoCategoria = document.getElementById("categoria");

// Elementos de pedidos
const pedidoProducto = document.getElementById("pedido-producto");
const pedidoCantidad = document.getElementById("pedido-cantidad");
const btnAgregarItem = document.getElementById("btn-agregar-item");
const btnConfirmarPedido = document.getElementById("btn-confirmar-pedido");
const btnVaciarCarrito = document.getElementById("btn-vaciar-carrito");
const btnRecargarPedidos = document.getElementById("btn-recargar-pedidos");
const carritoBody = document.getElementById("carrito-body");
const carritoVacio = document.getElementById("carrito-vacio");
const tablaCarrito = document.getElementById("tabla-carrito");
const pedidoTotal = document.getElementById("pedido-total");
const listaPedidos = document.getElementById("lista-pedidos");

// Estado en memoria
let productos = []; // productos mostrados en el listado (puede estar filtrado)
let productosParaPedido = []; // todos los productos disponibles para crear pedidos
let carrito = [];

// ---------------------------------------------------------------
// Mensajes en pantalla
// ---------------------------------------------------------------
function mostrarMensaje(texto, esError) {
  mensaje.textContent = texto;
  mensaje.className = esError ? "mensaje error" : "mensaje exito";
  mensaje.hidden = false;
  setTimeout(() => mensaje.hidden = true, 4000);
}

// fetch NO considera error un 400 o un 404: la promesa se cumple igual.
// Por eso se revisa response.ok. La API responde los errores como texto,
// así que se leen con response.text() y se lanzan para que los tome catch.
function leerRespuesta(response) {
  if (!response.ok) {
    return response.text().then(texto => {
      throw new Error(texto || "Ocurrió un error en la solicitud.");
    });
  }
  return response;
}

function formatearPrecio(valor) {
  const numero = Number(valor);
  if (Number.isNaN(numero)) {
    return valor;
  }
  return numero.toFixed(2);
}

// ---------------------------------------------------------------
// GET categorías: completa el formulario y el filtro
// ---------------------------------------------------------------
function cargarCategorias() {
  fetch(URL_CATEGORIAS)
    .then(leerRespuesta)
    .then(response => response.json())
    .then(categorias => {
      let opcionesFormulario = `<option value="">Seleccione una categoría</option>`;
      let opcionesFiltro = `<option value="">Todas</option>`;

      categorias.forEach(c => {
        opcionesFormulario += `<option value="${c.id}">${c.nombre}</option>`;
        opcionesFiltro += `<option value="${c.nombre}">${c.nombre}</option>`;
      });

      campoCategoria.innerHTML = opcionesFormulario;
      filtroCategoria.innerHTML = opcionesFiltro;
    })
    .catch(error => mostrarMensaje(error.message, true));
}

// ---------------------------------------------------------------
// GET productos: todos, o los de la categoría elegida en el filtro
// ---------------------------------------------------------------
function cargarProductos() {
  let url = URL_API;
  const hayFiltro = filtroCategoria.value !== "";

  if (hayFiltro) {
    // encodeURIComponent convierte espacios y tildes para que viajen bien en la URL
    url = URL_API + "/categoria/" + encodeURIComponent(filtroCategoria.value);
  }

  fetch(url)
    .then(leerRespuesta)
    .then(response => response.json())
    .then(datos => {
      productos = datos;
      mostrarProductos();
      // Si no hay filtro activo, esta respuesta también sirve para el selector de pedidos
      if (!hayFiltro) {
        productosParaPedido = datos;
        cargarOpcionesPedido();
      }
    })
    .catch(error => mostrarMensaje(error.message, true));
}

// Carga todos los productos (sin filtro) para el selector de pedidos
function cargarProductosParaPedido() {
  fetch(URL_API)
    .then(leerRespuesta)
    .then(response => response.json())
    .then(datos => {
      productosParaPedido = datos;
      cargarOpcionesPedido();
    })
    .catch(error => {
      // Si falla esta carga, al menos intentar usar los productos ya listados
      if (productosParaPedido.length === 0 && productos.length > 0) {
        productosParaPedido = productos;
        cargarOpcionesPedido();
      }
      mostrarMensaje("No se pudieron cargar los productos para el pedido: " + error.message, true);
    });
}

function mostrarProductos() {
  if (productos.length === 0) {
    lista.innerHTML = "<p>No hay productos para mostrar.</p>";
    return;
  }

  let html = "";

  productos.forEach(p => {
    const nombreCategoria = p.categoria ? p.categoria.nombre : "sin categoría";
    html += `
      <article class="tarjeta">
        <h3>${p.nombre}</h3>
        <p class="categoria">${nombreCategoria}</p>
        <p class="precio">$ ${formatearPrecio(p.precio)}</p>
        <p>Stock: ${p.stock}</p>
        <div class="acciones">
          <button onclick="editarProducto(${p.id})">Editar</button>
          <button class="peligro" onclick="eliminarProducto(${p.id})">Eliminar</button>
        </div>
      </article>
    `;
  });

  lista.innerHTML = html;
}

filtroCategoria.addEventListener("change", cargarProductos);

// ---------------------------------------------------------------
// POST y PUT: crear o actualizar (según el formulario tenga un id o no)
// ---------------------------------------------------------------
formulario.addEventListener("submit", function (evento) {
  evento.preventDefault();

  // La categoría se envía como objeto: la API espera { "id": ... }
  const producto = {
    nombre: campoNombre.value,
    precio: Number(campoPrecio.value),
    stock: Number(campoStock.value),
    categoria: { id: Number(campoCategoria.value) }
  };

  let url = URL_API;
  let metodo = "POST";

  if (campoId.value !== "") {
    url = URL_API + "/" + campoId.value;
    metodo = "PUT";
  }

  fetch(url, {
    method: metodo,
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(producto)
  })
    .then(leerRespuesta)
    .then(() => {
      mostrarMensaje("Producto guardado.", false);
      limpiarFormulario();
      cargarProductos();
    })
    .catch(error => mostrarMensaje(error.message, true));
});

// ---------------------------------------------------------------
// DELETE: eliminar producto
// La API responde 204 (sin cuerpo): no se llama a response.json().
// ---------------------------------------------------------------
function eliminarProducto(id) {
  if (!confirm("¿Eliminar el producto " + id + "?")) {
    return;
  }

  fetch(URL_API + "/" + id, { method: "DELETE" })
    .then(leerRespuesta)
    .then(() => {
      mostrarMensaje("Producto eliminado.", false);
      cargarProductos();
    })
    .catch(error => mostrarMensaje(error.message, true));
}

// ---------------------------------------------------------------
// Editar: pasa los datos del producto al formulario
// ---------------------------------------------------------------
function editarProducto(id) {
  const p = productos.find(producto => producto.id === id);
  if (!p) {
    return;
  }

  campoId.value = p.id;
  campoNombre.value = p.nombre;
  campoPrecio.value = p.precio;
  campoStock.value = p.stock;
  campoCategoria.value = p.categoria ? p.categoria.id : "";

  tituloFormulario.textContent = "Editando producto " + p.id;
  botonCancelar.hidden = false;
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function limpiarFormulario() {
  formulario.reset();
  campoId.value = "";
  tituloFormulario.textContent = "Nuevo producto";
  botonCancelar.hidden = true;
}

botonCancelar.addEventListener("click", limpiarFormulario);

// ---------------------------------------------------------------
// Pedidos: armado del carrito y envío a la API
// ---------------------------------------------------------------
function cargarOpcionesPedido() {
  if (productosParaPedido.length === 0) {
    pedidoProducto.innerHTML = `<option value="">No hay productos disponibles</option>`;
    return;
  }

  let opciones = `<option value="">Seleccione un producto</option>`;
  productosParaPedido.forEach(p => {
    opciones += `<option value="${p.id}">${p.nombre} (stock: ${p.stock}) - $${formatearPrecio(p.precio)}</option>`;
  });
  pedidoProducto.innerHTML = opciones;
}

function agregarItemAlCarrito() {
  const productoId = Number(pedidoProducto.value);
  const cantidad = Number(pedidoCantidad.value);

  if (!productoId) {
    mostrarMensaje("Seleccioná un producto para agregar al pedido.", true);
    return;
  }
  if (!Number.isInteger(cantidad) || cantidad <= 0) {
    mostrarMensaje("La cantidad debe ser un número entero mayor a 0.", true);
    return;
  }

  const producto = productosParaPedido.find(p => p.id === productoId);
  if (!producto) {
    mostrarMensaje("El producto seleccionado no es válido.", true);
    return;
  }

  const itemExistente = carrito.find(item => item.productoId === productoId);
  const cantidadEnCarrito = itemExistente ? itemExistente.cantidad : 0;
  const cantidadTotal = cantidadEnCarrito + cantidad;

  if (cantidadTotal > producto.stock) {
    mostrarMensaje(`Stock insuficiente para "${producto.nombre}". Disponible: ${producto.stock}.`, true);
    return;
  }

  if (itemExistente) {
    itemExistente.cantidad = cantidadTotal;
  } else {
    carrito.push({
      productoId: producto.id,
      nombre: producto.nombre,
      precio: Number(producto.precio),
      cantidad: cantidad
    });
  }

  pedidoCantidad.value = 1;
  renderizarCarrito();
}

function quitarItemDelCarrito(productoId) {
  carrito = carrito.filter(item => item.productoId !== productoId);
  renderizarCarrito();
}

function renderizarCarrito() {
  if (carrito.length === 0) {
    carritoBody.innerHTML = "";
    tablaCarrito.hidden = true;
    carritoVacio.hidden = false;
    pedidoTotal.textContent = "0.00";
    return;
  }

  let html = "";
  let total = 0;

  carrito.forEach(item => {
    const subtotal = item.precio * item.cantidad;
    total += subtotal;
    html += `
      <tr>
        <td>${item.nombre}</td>
        <td>$ ${formatearPrecio(item.precio)}</td>
        <td>${item.cantidad}</td>
        <td>$ ${formatearPrecio(subtotal)}</td>
        <td><button type="button" class="peligro chico" onclick="quitarItemDelCarrito(${item.productoId})">Quitar</button></td>
      </tr>
    `;
  });

  carritoBody.innerHTML = html;
  tablaCarrito.hidden = false;
  carritoVacio.hidden = true;
  pedidoTotal.textContent = formatearPrecio(total);
}

function vaciarCarrito() {
  carrito = [];
  renderizarCarrito();
}

function confirmarPedido() {
  if (carrito.length === 0) {
    mostrarMensaje("Agregá al menos un producto al pedido.", true);
    return;
  }

  const payload = {
    items: carrito.map(item => ({
      productoId: item.productoId,
      cantidad: item.cantidad
    }))
  };

  btnConfirmarPedido.disabled = true;

  fetch(URL_PEDIDOS, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  })
    .then(leerRespuesta)
    .then(response => response.json())
    .then(pedido => {
      mostrarMensaje(`Pedido #${pedido.id} creado correctamente. Total: $${formatearPrecio(pedido.total)}.`, false);
      carrito = [];
      renderizarCarrito();
      cargarProductos(); // refresca listado (y stock)
      cargarProductosParaPedido(); // refresca selector de pedidos con stock actualizado
      cargarPedidos();
    })
    .catch(error => mostrarMensaje(error.message, true))
    .finally(() => {
      btnConfirmarPedido.disabled = false;
    });
}

// ---------------------------------------------------------------
// Listado de pedidos realizados
// ---------------------------------------------------------------
function cargarPedidos() {
  fetch(URL_PEDIDOS)
    .then(leerRespuesta)
    .then(response => response.json())
    .then(pedidos => mostrarPedidos(pedidos))
    .catch(error => {
      listaPedidos.innerHTML = `<p class="vacio">No se pudieron cargar los pedidos.</p>`;
      console.error(error);
    });
}

function mostrarPedidos(pedidos) {
  if (!pedidos || pedidos.length === 0) {
    listaPedidos.innerHTML = `<p class="vacio">No hay pedidos realizados.</p>`;
    return;
  }

  let html = "";
  pedidos.forEach(pedido => {
    const fecha = pedido.fecha ? new Date(pedido.fecha).toLocaleString("es-AR") : "Sin fecha";
    const items = pedido.items || [];
    const itemsHtml = items.map(item => {
      const nombre = item.producto ? item.producto.nombre : "Producto";
      const subtotal = item.subtotal != null ? item.subtotal : (Number(item.precioUnitario) * item.cantidadDeseada);
      return `<li>${nombre} x ${item.cantidadDeseada} — $${formatearPrecio(subtotal)}</li>`;
    }).join("");

    html += `
      <article class="tarjeta pedido">
        <div class="pedido-header">
          <h3>Pedido #${pedido.id}</h3>
          <span class="precio">$ ${formatearPrecio(pedido.total)}</span>
        </div>
        <p class="categoria">${fecha}</p>
        <ul class="pedido-items">${itemsHtml || "<li>Sin items</li>"}</ul>
      </article>
    `;
  });

  listaPedidos.innerHTML = html;
}

btnAgregarItem.addEventListener("click", agregarItemAlCarrito);
btnConfirmarPedido.addEventListener("click", confirmarPedido);
btnVaciarCarrito.addEventListener("click", vaciarCarrito);
btnRecargarPedidos.addEventListener("click", cargarPedidos);

// Carga inicial
cargarCategorias();
cargarProductos();
cargarProductosParaPedido();
cargarPedidos();
renderizarCarrito();
