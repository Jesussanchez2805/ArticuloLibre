const state = {
    articulos: [],
    clientes: [],
    pedidos: [],
    busquedaActual: ''
};

const ESTADOS_PEDIDO = ['PENDIENTE', 'CONFIRMADO', 'ENVIADO', 'ENTREGADO', 'CANCELADO'];

const formatoPrecio = new Intl.NumberFormat('es-CO', {
    style: 'currency',
    currency: 'COP',
    maximumFractionDigits: 0
});

// Utilidades HTTP y UI
async function apiFetch(url, options = {}) {
    const config = {
        headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
        ...options
    };
    const response = await fetch(url, config);

    if (response.status === 204) {
        return null;
    }

    const data = await response.json().catch(() => null);
    if (!response.ok) {
        const mensaje = data?.detail || data?.title || 'Ocurrió un error al procesar la solicitud';
        throw new Error(mensaje);
    }
    return data;
}

function mostrarToast(mensaje, tipo = 'success') {
    const toast = document.getElementById('toast');
    toast.textContent = mensaje;
    toast.className = `ml-toast ${tipo}`;
    clearTimeout(toast._timer);
    toast._timer = setTimeout(() => toast.classList.add('hidden'), 3500);
}

function abrirModal(id) {
    document.getElementById(id).classList.remove('hidden');
}

function cerrarModal(id) {
    document.getElementById(id).classList.add('hidden');
}

function cambiarTab(tabName) {
    document.querySelectorAll('.ml-nav-btn').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.tab === tabName);
    });
    document.querySelectorAll('.ml-section').forEach(sec => {
        sec.classList.toggle('active', sec.id === `tab-${tabName}`);
    });
}

function crearSvgPlaceholder() {
    const svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
    svg.setAttribute('viewBox', '0 0 64 64');
    svg.setAttribute('width', '64');
    svg.setAttribute('height', '64');
    svg.innerHTML = `
        <rect x="10" y="18" width="44" height="34" rx="4" fill="#FFE600" stroke="#2D3277" stroke-width="2.5"/>
        <path d="M10 26 H54" stroke="#2D3277" stroke-width="2.5"/>
        <path d="M24 18 L28 10 H36 L40 18" fill="none" stroke="#2D3277" stroke-width="2.5"/>
    `;
    return svg;
}

// Carga de datos
async function cargarTodo() {
    await Promise.all([cargarArticulos(), cargarClientes(), cargarPedidos()]);
}

async function cargarArticulos() {
    const query = state.busquedaActual ? `?buscar=${encodeURIComponent(state.busquedaActual)}` : '';
    state.articulos = await apiFetch(`/api/articulos${query}`);
    document.getElementById('count-articulos').textContent = state.articulos.length;

    const statusEl = document.getElementById('search-status');
    const limpiarBtn = document.getElementById('btn-limpiar-busqueda');
    if (state.busquedaActual) {
        statusEl.textContent = `Resultados para "${state.busquedaActual}" (${state.articulos.length})`;
        limpiarBtn.classList.remove('hidden');
    } else {
        statusEl.textContent = 'Explora el catálogo disponible';
        limpiarBtn.classList.add('hidden');
    }

    renderArticulos();
}

async function cargarClientes() {
    state.clientes = await apiFetch('/api/clientes');
    document.getElementById('count-clientes').textContent = state.clientes.length;
    renderClientes();
    renderSelectoresClientes();
}

async function cargarPedidos() {
    const clienteId = document.getElementById('filtro-cliente').value;
    const query = clienteId ? `?clienteId=${encodeURIComponent(clienteId)}` : '';
    state.pedidos = await apiFetch(`/api/pedidos${query}`);
    document.getElementById('count-pedidos').textContent = state.pedidos.length;
    renderPedidos();
}

// Renderizado seguro del DOM
function renderArticulos() {
    const grid = document.getElementById('articulos-grid');
    grid.innerHTML = '';

    if (state.articulos.length === 0) {
        const empty = document.createElement('div');
        empty.className = 'ml-empty';
        empty.textContent = 'No hay artículos para mostrar. ¡Publica el primero!';
        grid.appendChild(empty);
        return;
    }

    state.articulos.forEach(art => {
        const card = document.createElement('article');
        card.className = 'ml-product-card';

        const imgBox = document.createElement('div');
        imgBox.className = 'ml-product-img';
        if (art.imagenUrl) {
            const img = document.createElement('img');
            img.src = art.imagenUrl;
            img.alt = art.nombre;
            img.onerror = () => {
                imgBox.innerHTML = '';
                imgBox.appendChild(crearSvgPlaceholder());
            };
            imgBox.appendChild(img);
        } else {
            imgBox.appendChild(crearSvgPlaceholder());
        }

        const body = document.createElement('div');
        body.className = 'ml-product-body';

        const price = document.createElement('div');
        price.className = 'ml-price';
        price.textContent = formatoPrecio.format(art.precio);
        body.appendChild(price);

        if (art.envioGratis) {
            const envio = document.createElement('div');
            envio.className = 'ml-free-shipping';
            envio.textContent = 'Envío gratis';
            body.appendChild(envio);
        }

        const title = document.createElement('h3');
        title.className = 'ml-product-title';
        title.textContent = art.nombre;
        body.appendChild(title);

        if (art.descripcion) {
            const desc = document.createElement('p');
            desc.className = 'ml-product-desc';
            desc.textContent = art.descripcion;
            body.appendChild(desc);
        }

        const stock = document.createElement('div');
        stock.className = art.stock > 0 ? 'ml-stock-tag' : 'ml-stock-tag ml-stock-out';
        stock.textContent = art.stock > 0 ? `Stock disponible: ${art.stock}` : 'Sin stock disponible';
        body.appendChild(stock);

        const actions = document.createElement('div');
        actions.className = 'ml-product-actions';

        const btnComprar = document.createElement('button');
        btnComprar.className = 'ml-btn ml-btn-primary ml-btn-sm ml-btn-buy';
        btnComprar.textContent = 'Comprar';
        btnComprar.disabled = art.stock <= 0;
        btnComprar.addEventListener('click', () => abrirModalPedido(art.id));

        const btnEditar = document.createElement('button');
        btnEditar.className = 'ml-btn ml-btn-secondary ml-btn-sm';
        btnEditar.textContent = 'Editar';
        btnEditar.addEventListener('click', () => abrirModalArticulo(art));

        const btnEliminar = document.createElement('button');
        btnEliminar.className = 'ml-btn ml-btn-danger ml-btn-sm';
        btnEliminar.textContent = 'Eliminar';
        btnEliminar.addEventListener('click', () => eliminarArticulo(art.id));

        actions.append(btnComprar, btnEditar, btnEliminar);
        body.appendChild(actions);

        card.append(imgBox, body);
        grid.appendChild(card);
    });
}

function renderClientes() {
    const tbody = document.getElementById('clientes-tbody');
    tbody.innerHTML = '';

    if (state.clientes.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="ml-muted">No hay clientes registrados.</td></tr>';
        return;
    }

    state.clientes.forEach(cli => {
        const tr = document.createElement('tr');

        [cli.id, cli.nombre, cli.email, cli.telefono || '—', cli.direccion || '—'].forEach(valor => {
            const td = document.createElement('td');
            td.textContent = valor;
            tr.appendChild(td);
        });

        const tdAcc = document.createElement('td');
        const wrap = document.createElement('div');
        wrap.className = 'ml-actions-row';

        const btnEditar = document.createElement('button');
        btnEditar.className = 'ml-btn ml-btn-secondary ml-btn-sm';
        btnEditar.textContent = 'Editar';
        btnEditar.addEventListener('click', () => abrirModalCliente(cli));

        const btnEliminar = document.createElement('button');
        btnEliminar.className = 'ml-btn ml-btn-danger ml-btn-sm';
        btnEliminar.textContent = 'Eliminar';
        btnEliminar.addEventListener('click', () => eliminarCliente(cli.id));

        wrap.append(btnEditar, btnEliminar);
        tdAcc.appendChild(wrap);
        tr.appendChild(tdAcc);
        tbody.appendChild(tr);
    });
}

function renderPedidos() {
    const tbody = document.getElementById('pedidos-tbody');
    tbody.innerHTML = '';

    if (state.pedidos.length === 0) {
        tbody.innerHTML = '<tr><td colspan="9" class="ml-muted">Aún no hay pedidos registrados.</td></tr>';
        return;
    }

    state.pedidos.forEach(ped => {
        const tr = document.createElement('tr');
        const fecha = ped.fechaCreacion ? new Date(ped.fechaCreacion).toLocaleString('es-CO') : '—';

        [
            `#${ped.id}`,
            ped.clienteNombre,
            ped.articuloNombre,
            ped.cantidad,
            formatoPrecio.format(ped.precioUnitario),
            formatoPrecio.format(ped.total)
        ].forEach(valor => {
            const td = document.createElement('td');
            td.textContent = valor;
            tr.appendChild(td);
        });

        const tdEstado = document.createElement('td');
        const selectEstado = document.createElement('select');
        selectEstado.className = `ml-select ml-badge ml-badge-${ped.estado}`;
        selectEstado.disabled = ped.estado === 'CANCELADO';
        ESTADOS_PEDIDO.forEach(est => {
            const opt = document.createElement('option');
            opt.value = est;
            opt.textContent = est;
            opt.selected = est === ped.estado;
            selectEstado.appendChild(opt);
        });
        selectEstado.addEventListener('change', () => cambiarEstadoPedido(ped.id, selectEstado.value));
        tdEstado.appendChild(selectEstado);
        tr.appendChild(tdEstado);

        const tdFecha = document.createElement('td');
        tdFecha.textContent = fecha;
        tr.appendChild(tdFecha);

        const tdAcc = document.createElement('td');
        const btnEliminar = document.createElement('button');
        btnEliminar.className = 'ml-btn ml-btn-danger ml-btn-sm';
        btnEliminar.textContent = 'Eliminar';
        btnEliminar.addEventListener('click', () => eliminarPedido(ped.id));
        tdAcc.appendChild(btnEliminar);
        tr.appendChild(tdAcc);

        tbody.appendChild(tr);
    });
}

function renderSelectoresClientes() {
    const filtro = document.getElementById('filtro-cliente');
    const actual = filtro.value;
    filtro.innerHTML = '<option value="">Todos los clientes</option>';
    state.clientes.forEach(c => {
        const opt = document.createElement('option');
        opt.value = c.id;
        opt.textContent = c.nombre;
        filtro.appendChild(opt);
    });
    filtro.value = actual;
}

// Modales y formularios
function abrirModalArticulo(articulo = null) {
    document.getElementById('modal-articulo-titulo').textContent = articulo ? 'Editar artículo' : 'Publicar artículo';
    document.getElementById('articulo-id').value = articulo?.id || '';
    document.getElementById('articulo-nombre').value = articulo?.nombre || '';
    document.getElementById('articulo-descripcion').value = articulo?.descripcion || '';
    document.getElementById('articulo-precio').value = articulo?.precio || '';
    document.getElementById('articulo-stock').value = articulo?.stock ?? 1;
    document.getElementById('articulo-imagen').value = articulo?.imagenUrl || '';
    document.getElementById('articulo-envio').checked = articulo ? articulo.envioGratis : true;
    abrirModal('modal-articulo');
}

function abrirModalCliente(cliente = null) {
    document.getElementById('modal-cliente-titulo').textContent = cliente ? 'Editar cliente' : 'Nuevo cliente';
    document.getElementById('cliente-id').value = cliente?.id || '';
    document.getElementById('cliente-nombre').value = cliente?.nombre || '';
    document.getElementById('cliente-email').value = cliente?.email || '';
    document.getElementById('cliente-telefono').value = cliente?.telefono || '';
    document.getElementById('cliente-direccion').value = cliente?.direccion || '';
    abrirModal('modal-cliente');
}

function abrirModalPedido(articuloPreseleccionadoId = null) {
    if (state.clientes.length === 0) {
        mostrarToast('Primero registra al menos un cliente', 'error');
        cambiarTab('clientes');
        abrirModalCliente();
        return;
    }
    const disponibles = state.articulos.filter(a => a.stock > 0);
    if (disponibles.length === 0) {
        mostrarToast('No hay artículos con stock disponible', 'error');
        return;
    }

    const selCliente = document.getElementById('pedido-cliente');
    selCliente.innerHTML = '';
    state.clientes.forEach(c => {
        const opt = document.createElement('option');
        opt.value = c.id;
        opt.textContent = `${c.nombre} (${c.email})`;
        selCliente.appendChild(opt);
    });

    const selArticulo = document.getElementById('pedido-articulo');
    selArticulo.innerHTML = '';
    disponibles.forEach(a => {
        const opt = document.createElement('option');
        opt.value = a.id;
        opt.textContent = `${a.nombre} — ${formatoPrecio.format(a.precio)} (stock: ${a.stock})`;
        opt.dataset.precio = a.precio;
        selArticulo.appendChild(opt);
    });

    if (articuloPreseleccionadoId) {
        selArticulo.value = String(articuloPreseleccionadoId);
    }
    document.getElementById('pedido-cantidad').value = 1;
    actualizarPreviewTotalPedido();
    abrirModal('modal-pedido');
}

function actualizarPreviewTotalPedido() {
    const sel = document.getElementById('pedido-articulo');
    const opcion = sel.selectedOptions[0];
    const precio = opcion ? Number(opcion.dataset.precio || 0) : 0;
    const cantidad = Math.max(1, Number(document.getElementById('pedido-cantidad').value || 1));
    document.getElementById('pedido-total-preview').textContent = formatoPrecio.format(precio * cantidad);
}

// Acciones CRUD
async function guardarArticulo(event) {
    event.preventDefault();
    const id = document.getElementById('articulo-id').value;
    const payload = {
        nombre: document.getElementById('articulo-nombre').value,
        descripcion: document.getElementById('articulo-descripcion').value,
        precio: Number(document.getElementById('articulo-precio').value),
        stock: Number(document.getElementById('articulo-stock').value),
        envioGratis: document.getElementById('articulo-envio').checked,
        imagenUrl: document.getElementById('articulo-imagen').value
    };

    try {
        await apiFetch(id ? `/api/articulos/${id}` : '/api/articulos', {
            method: id ? 'PUT' : 'POST',
            body: JSON.stringify(payload)
        });
        cerrarModal('modal-articulo');
        mostrarToast(id ? 'Artículo actualizado' : 'Artículo publicado');
        await cargarArticulos();
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

async function eliminarArticulo(id) {
    if (!confirm('¿Eliminar este artículo?')) return;
    try {
        await apiFetch(`/api/articulos/${id}`, { method: 'DELETE' });
        mostrarToast('Artículo eliminado');
        await cargarArticulos();
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

async function guardarCliente(event) {
    event.preventDefault();
    const id = document.getElementById('cliente-id').value;
    const payload = {
        nombre: document.getElementById('cliente-nombre').value,
        email: document.getElementById('cliente-email').value,
        telefono: document.getElementById('cliente-telefono').value,
        direccion: document.getElementById('cliente-direccion').value
    };

    try {
        await apiFetch(id ? `/api/clientes/${id}` : '/api/clientes', {
            method: id ? 'PUT' : 'POST',
            body: JSON.stringify(payload)
        });
        cerrarModal('modal-cliente');
        mostrarToast(id ? 'Cliente actualizado' : 'Cliente registrado');
        await cargarClientes();
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

async function eliminarCliente(id) {
    if (!confirm('¿Eliminar este cliente?')) return;
    try {
        await apiFetch(`/api/clientes/${id}`, { method: 'DELETE' });
        mostrarToast('Cliente eliminado');
        await cargarClientes();
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

async function guardarPedido(event) {
    event.preventDefault();
    const payload = {
        clienteId: Number(document.getElementById('pedido-cliente').value),
        articuloId: Number(document.getElementById('pedido-articulo').value),
        cantidad: Number(document.getElementById('pedido-cantidad').value)
    };

    try {
        await apiFetch('/api/pedidos', {
            method: 'POST',
            body: JSON.stringify(payload)
        });
        cerrarModal('modal-pedido');
        mostrarToast('Pedido creado con éxito');
        await Promise.all([cargarArticulos(), cargarPedidos()]);
        cambiarTab('pedidos');
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

async function cambiarEstadoPedido(id, estado) {
    try {
        await apiFetch(`/api/pedidos/${id}/estado`, {
            method: 'PATCH',
            body: JSON.stringify({ estado })
        });
        mostrarToast(`Pedido #${id} actualizado a ${estado}`);
        await Promise.all([cargarArticulos(), cargarPedidos()]);
    } catch (error) {
        mostrarToast(error.message, 'error');
        await cargarPedidos();
    }
}

async function eliminarPedido(id) {
    if (!confirm(`¿Eliminar el pedido #${id}?`)) return;
    try {
        await apiFetch(`/api/pedidos/${id}`, { method: 'DELETE' });
        mostrarToast('Pedido eliminado');
        await Promise.all([cargarArticulos(), cargarPedidos()]);
    } catch (error) {
        mostrarToast(error.message, 'error');
    }
}

// Eventos
document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('[data-tab]').forEach(el => {
        el.addEventListener('click', event => {
            event.preventDefault();
            cambiarTab(el.dataset.tab);
        });
    });

    document.querySelectorAll('[data-close]').forEach(btn => {
        btn.addEventListener('click', () => cerrarModal(btn.dataset.close));
    });

    document.querySelectorAll('.ml-modal').forEach(modal => {
        modal.addEventListener('click', event => {
            if (event.target === modal) cerrarModal(modal.id);
        });
    });

    document.addEventListener('keydown', event => {
        if (event.key === 'Escape') {
            document.querySelectorAll('.ml-modal').forEach(m => m.classList.add('hidden'));
        }
    });

    document.getElementById('search-form').addEventListener('submit', async event => {
        event.preventDefault();
        state.busquedaActual = document.getElementById('search-input').value.trim();
        cambiarTab('articulos');
        await cargarArticulos();
    });

    document.getElementById('btn-limpiar-busqueda').addEventListener('click', async () => {
        document.getElementById('search-input').value = '';
        state.busquedaActual = '';
        await cargarArticulos();
    });

    document.getElementById('btn-nuevo-articulo').addEventListener('click', () => abrirModalArticulo());
    document.getElementById('btn-nuevo-cliente').addEventListener('click', () => abrirModalCliente());
    document.getElementById('btn-nuevo-pedido').addEventListener('click', () => abrirModalPedido());
    document.getElementById('btn-banner-nuevo-pedido').addEventListener('click', () => abrirModalPedido());

    document.getElementById('form-articulo').addEventListener('submit', guardarArticulo);
    document.getElementById('form-cliente').addEventListener('submit', guardarCliente);
    document.getElementById('form-pedido').addEventListener('submit', guardarPedido);

    document.getElementById('pedido-articulo').addEventListener('change', actualizarPreviewTotalPedido);
    document.getElementById('pedido-cantidad').addEventListener('input', actualizarPreviewTotalPedido);
    document.getElementById('filtro-cliente').addEventListener('change', cargarPedidos);

    cargarTodo().catch(err => mostrarToast(err.message, 'error'));
});
