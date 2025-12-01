package com.edu.workspace.ui.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.edu.workspace.R
import com.edu.workspace.databinding.FragmentHomeBinding
import androidx.navigation.fragment.findNavController
import androidx.core.os.bundleOf
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.edu.workspace.network.ApiEndpoints
import okhttp3.OkHttpClient
import okio.IOException


class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var entornosAdapter: EntornosAdapter
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        homeViewModel = ViewModelProvider(this).get(HomeViewModel::class.java)
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configurar SwipeRefreshLayout
        swipeRefreshLayout = binding.root.findViewById(R.id.swipeRefreshLayout)
        swipeRefreshLayout.setOnRefreshListener {
            // Ejecutar la recarga de entornos
            homeViewModel.loadEntornos(requireContext())
        }

        //btn para cambiar de estado
        binding.btnToggleEstado.setOnClickListener {
            val entornoSeleccionado = homeViewModel.entornos.value?.find {
                it.nombre == homeViewModel.mainScenario.value
            }

            if (entornoSeleccionado != null) {
                toggleEstadoEntorno(entornoSeleccionado._id, entornoSeleccionado.usuario)
            } else {
                Toast.makeText(requireContext(), "No se encontró el entorno seleccionado", Toast.LENGTH_SHORT).show()
            }
        }


        // Configurar RecyclerView para entornos
        setupEntornosRecycler()

        // Observar cambios en los datos
        observeViewModel()

        // Cargar entornos desde el servidor
        homeViewModel.loadEntornos(requireContext())

        // Manejar clic en entorno principal para abrir detalle
        binding.tvMainScenarioTitle.setOnClickListener {
            val entornoSeleccionado = homeViewModel.entornos.value?.find {
                it.nombre == homeViewModel.mainScenario.value
            }

            entornoSeleccionado?.let {
                val bundle = Bundle().apply {
                    putString("_id", it._id)
                    putString("nombre", it.nombre)
                    putString("horaInicio", it.horaInicio)
                    putString("horaFin", it.horaFin)
                }

                val detalleFragment = DetalleEntornoFragment()
                detalleFragment.arguments = bundle

                parentFragmentManager.beginTransaction()
                    .replace(R.id.DetalleEntornoFragment, detalleFragment) // ⚠️ Asegúrate de que este ID sea correcto
                    .addToBackStack(null)
                    .commit()
            } ?: run {
                Toast.makeText(requireContext(), "No se encontró el entorno seleccionado", Toast.LENGTH_SHORT).show()
            }
        }


        binding.botonIrDetalle.setOnClickListener {
            val entornoSeleccionado = homeViewModel.entornos.value?.find {
                it.nombre == homeViewModel.mainScenario.value
            }

            entornoSeleccionado?.let {
                val estadoTexto = if (it.estado) "Activo" else "Inactivo"
                binding.tvMainScenarioStatus.text = "Estado: $estadoTexto"
            } ?: run {
                binding.tvMainScenarioStatus.text = "Estado: Desconocido"
            }
            33
            entornoSeleccionado?.let {
                val bundle = bundleOf(
                    "_id" to it._id,
                    "nombre" to it.nombre

                )

                findNavController().navigate(R.id.DetalleEntornoFragment, bundle)
            } ?: run {
                Toast.makeText(requireContext(), "No se encontró el entorno seleccionado", Toast.LENGTH_SHORT).show()
            }
        }

    }

    private fun aplicarFondoSegunNombre(nombre: String) {
        val nombreLower = nombre.lowercase()
        val fondoRes = when {
            nombreLower.contains("tarea") -> R.drawable.bg_estudio
            nombreLower.contains("dormir") || nombreLower.contains("descanso") -> R.drawable.bg_dormir
            nombreLower.contains("cocina") -> R.drawable.bg_cocina
            nombreLower.contains("ejercicio") || nombreLower.contains("gimnasio") -> R.drawable.bg_ejercicio
            nombreLower.contains("baño") || nombreLower.contains("ducha") -> R.drawable.bg_bano
            nombreLower.contains("trabajo") || nombreLower.contains("oficina") -> R.drawable.bg_trabajo
            nombreLower.contains("jardín") || nombreLower.contains("plantas") -> R.drawable.bg_jardin
            nombreLower.contains("Sala") || nombreLower.contains("sala") -> R.drawable.sala
            else -> R.drawable.bg_gradient
        }

        binding.ivScenarioBackground.setImageResource(fondoRes)
        binding.ivScenarioBackground.alpha = 0.25f
    }


    private fun toggleEstadoEntorno(entornoId: String, usuarioId: String) {
        val url = ApiEndpoints.toogleEntorno(entornoId, usuarioId)

        Thread {
            try {
                val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                connection.requestMethod = "PUT"
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                connection.doOutput = true

                val responseCode = connection.responseCode
                if (responseCode == 200) {
                    requireActivity().runOnUiThread {
                        Toast.makeText(requireContext(), "Estado cambiado correctamente", Toast.LENGTH_SHORT).show()
                        homeViewModel.loadEntornos(requireContext()) // Recargar entornos
                    }
                } else {
                    requireActivity().runOnUiThread {
                        Toast.makeText(requireContext(), "Error al cambiar estado: $responseCode", Toast.LENGTH_SHORT).show()
                    }
                }

                connection.disconnect()
            } catch (e: Exception) {
                requireActivity().runOnUiThread {
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun setupEntornosRecycler() {
        entornosAdapter = EntornosAdapter()
        binding.recyclerSecondaryScenarios.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = entornosAdapter
        }
    }

    // En HomeFragment, agrega esta función para actualizar los indicadores
    // En HomeFragment, actualiza la función actualizarEstiloMusica:
    private fun actualizarEstiloMusica(playlist: List<HomeViewModel.PlaylistInfo>) {
        if (playlist.isNotEmpty()) {
            val primerTema = playlist.first()

            // Usar la función obtenerNombreTema() para manejar ambos formatos
            val nombreTema = primerTema.obtenerNombreTema()

            // Mapear IDs a nombres descriptivos si es necesario (opcional)
            val estiloMusica = when (primerTema.id) {
                "1" -> "Relajante"
                "2" -> "Energética"
                "3" -> "Fiesta"
                "4" -> "Naturaleza"
                "5" -> "Concentración"
                else -> nombreTema
            }

            binding.tvMusicType.text = estiloMusica
        } else {
            binding.tvMusicType.text = "Sin música"
        }
    }

    // También actualiza la función actualizarIndicadoresSensores para que sea más clara:
    private fun actualizarIndicadoresSensores(entorno: HomeViewModel.Entorno) {
        val sensores = entorno.sensores
        Log.d("HomeFragment", "Actualizando indicadores para entorno: ${entorno.nombre}")
        Log.d("HomeFragment", "Total de sensores: ${sensores.size}")
        sensores.forEach { sensor ->
            Log.d("HomeFragment", "Sensor: ${sensor.nombreSensor}, Tipo: ${sensor.tipoSensor}, Valor: ${sensor.valorSensor}")
        }

        // Buscar sensores específicos
        val sensorLuz = sensores.find { it.tipoSensor == "LIGHT" }
        val sensorVentilador = sensores.find { it.tipoSensor == "FAN" }
        val sensorAireAcondicionado = sensores.find { it.tipoSensor == "AIR_CONDITIONER" }

        // Actualizar estado de luces (basado en el estado del entorno, no en valorSensor)
        actualizarEstadoLuces(sensorLuz, entorno.estado)

        // Actualizar velocidad del ventilador (basado en el estado del entorno, no en valorSensor)
        actualizarEstadoVentilador(sensorVentilador, entorno.estado)

        // Actualizar estilo de música
        actualizarEstiloMusica(entorno.playlist)

        // Opcional: Actualizar estado del aire acondicionado si quieres mostrarlo en otro lugar
        actualizarEstadoAireAcondicionado(sensorAireAcondicionado)
    }

    // Funciones auxiliares para mayor claridad:
    private fun actualizarEstadoLuces(sensorLuz: HomeViewModel.Sensor?, estadoEntorno: Boolean) {
        sensorLuz?.let { luz ->
            // Las luces están encendidas si el entorno está activo (estado: true)
            val estadoLuz = if (estadoEntorno) "Encendidas" else "Apagadas"
            binding.tvLightStatus.text = estadoLuz

            val colorLuz = if (estadoEntorno) {
                ContextCompat.getColor(requireContext(), R.color.green)
            } else {
                ContextCompat.getColor(requireContext(), R.color.gray)
            }
            binding.tvLightStatus.setTextColor(colorLuz)
        } ?: run {
            binding.tvLightStatus.text = "No disponible"
            binding.tvLightStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray))
        }
    }

    private fun actualizarEstadoVentilador(sensorVentilador: HomeViewModel.Sensor?, estadoEntorno: Boolean) {
        sensorVentilador?.let { fan ->
            // El ventilador está encendido si el entorno está activo (estado: true)
            val velocidad = if (estadoEntorno) {
                // Si está activo, mostrar velocidad basada en valorSensor, o "Encendido" si no hay valor específico
                when {
                    fan.valorSensor == 0 -> "Encendido" // Si el entorno está activo pero valorSensor es 0, mostrar "Encendido"
                    fan.valorSensor <= 85 -> "Baja"
                    fan.valorSensor <= 170 -> "Media"
                    else -> "Alta"
                }
            } else {
                "Apagado"
            }
            binding.tvFanSpeed.text = velocidad
        } ?: run {
            binding.tvFanSpeed.text = "No disponible"
        }
    }

    private fun actualizarEstadoAireAcondicionado(sensorAC: HomeViewModel.Sensor?) {
        // Puedes usar esta función si quieres mostrar el estado del AC en otro TextView
        sensorAC?.let { ac ->
            val estadoAC = if (ac.valorSensor > 0) "Encendido" else "Apagado"
            // binding.tvACStatus.text = estadoAC // Si tienes un TextView para esto

        }
    }

    // En observeViewModel, llama a la función cuando se actualice el entorno
    private fun observeViewModel() {
        homeViewModel.mainScenario.observe(viewLifecycleOwner) { scenario ->
            binding.tvMainScenarioTitle.text = scenario

            val entorno = homeViewModel.entornos.value?.find { it.nombre == scenario }
            entorno?.let {
                val estadoTexto = if (it.estado) "Activo" else "Inactivo"
                binding.tvMainScenarioStatus.text = "Estado: $estadoTexto"
                binding.btnToggleEstado.text = if (it.estado) "Desactivar" else "Activar"

                if (it.estado) {
                    binding.btnToggleEstado.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.green))
                } else {
                    binding.btnToggleEstado.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.gray))
                }

                aplicarFondoSegunNombre(it.nombre)
                actualizarIndicadoresSensores(it) // ← ¡Esta es la línea importante!
            }
        }

        homeViewModel.entornos.observe(viewLifecycleOwner) { entornos ->
            entornosAdapter.submitList(entornos)
            swipeRefreshLayout.isRefreshing = false

            // Actualizar indicadores si el entorno principal está en la lista
            val entornoPrincipal = homeViewModel.mainScenario.value?.let { mainNombre ->
                entornos.find { it.nombre == mainNombre }
            }
            entornoPrincipal?.let {
                actualizarIndicadoresSensores(it)
            }
        }

        homeViewModel.loadError.observe(viewLifecycleOwner) { error ->
            if (error) {
                swipeRefreshLayout.isRefreshing = false
                Toast.makeText(requireContext(), "Error al cargar entornos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // Adaptador para la lista de entornos secundarios
    private inner class EntornosAdapter : RecyclerView.Adapter<EntornosAdapter.ViewHolder>() {

        private var entornos = listOf<HomeViewModel.Entorno>()

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val textEntorno: TextView = itemView.findViewById(R.id.tvScenarioName)
            val textHorario: TextView = itemView.findViewById(R.id.tvHorario)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_secondary_scenario, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val entorno = entornos[position]
            holder.textEntorno.text = entorno.nombre
            holder.textHorario.text = "${entorno.horaInicio} - ${entorno.horaFin}"

            holder.itemView.setOnClickListener {
                // Actualizar el escenario principal
                homeViewModel.setMainScenario(entorno.nombre)
            }
        }
        override fun getItemCount() = entornos.size

        fun submitList(newList: List<HomeViewModel.Entorno>) {
            entornos = newList
            notifyDataSetChanged()
        }

    }
}
