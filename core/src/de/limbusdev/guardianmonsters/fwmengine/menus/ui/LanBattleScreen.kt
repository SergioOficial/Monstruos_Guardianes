package de.limbusdev.guardianmonsters.fwmengine.menus.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.ui.TextField
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.FitViewport
import de.limbusdev.guardianmonsters.Constant
import de.limbusdev.guardianmonsters.services.Services
import de.limbusdev.guardianmonsters.fwmengine.managers.SaveGameManager
import de.limbusdev.guardianmonsters.guardians.monsters.Team
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Two-player turn-based LAN duel. Both devices must be connected to the same Wi-Fi
 * network or to one device's hotspot. The host listens on TCP port 47821.
 */
class LanBattleScreen(private val slot: Int = SaveGameManager.activeSlot()) : Screen {
    private val stage = Stage(FitViewport(Constant.WIDTHf, Constant.HEIGHTf))
    private val skin: Skin = Services.UI().defaultSkin
    private val status = Label("Conecta dos dispositivos a la misma red Wi-Fi.", skin)
    private val address = Label("", skin)
    private val hpLabel = Label("Tu equipo: 100 HP     Rival: 100 HP", skin)
    private val turnLabel = Label("Esperando partida", skin)
    // The default skin has no registered TextFieldStyle. Build one from
    // drawables/fonts that are already present so opening LAN never crashes.
    private val ipField = TextField("", TextField.TextFieldStyle().apply {
        font = skin.getFont("font16")
        fontColor = com.badlogic.gdx.graphics.Color.WHITE
        background = skin.getDrawable("black")
        cursor = skin.getDrawable("black")
        selection = skin.getDrawable("black")
    })
    private val attackButton = TextButton("ATACAR", skin, "button-96x32")
    private val defendButton = TextButton("DEFENDER", skin, "button-96x32")
    private val hostButton = TextButton("CREAR PARTIDA", skin, "button-96x32")
    private val joinButton = TextButton("UNIRSE", skin, "button-96x32")
    private val backButton = TextButton("VOLVER", skin, "button-96x32")

    @Volatile private var socket: Socket? = null
    @Volatile private var server: ServerSocket? = null
    @Volatile private var writer: PrintWriter? = null
    private val closed = AtomicBoolean(false)
    private var isHost = false
    private var myHp = 100
    private var enemyHp = 100
    private var turn = 1
    private var defending = false
    private var enemyDefending = false
    private var gameStarted = false
    private var myName = "Jugador"
    private var enemyName = "Rival"
    private var myAttackPower = 15
    private var enemyAttackPower = 15
    private var guardianCount = 0

    init {
        SaveGameManager.selectSlot(slot)
        val profile = SaveGameManager.getProfile(slot)
        myName = profile.playerName
        // Team is a domain model, not a LibGDX ArrayMap. Use a valid empty team
        // when a damaged save cannot be read so LAN setup remains open.
        val savedTeam = runCatching { SaveGameManager.getCurrentGameState().team }
            .getOrElse { Team(7, 1, 1) }
        guardianCount = savedTeam.size
        val levels = savedTeam.values().mapNotNull { monster ->
            runCatching { monster.stats.level }.getOrNull()
        }
        myHp = (100 + guardianCount * 20 + levels.sum() * 5).coerceAtMost(500)
        myAttackPower = (15 + guardianCount * 3 + (levels.maxOrNull() ?: 0) * 2).coerceAtMost(60)
        enemyHp = 100
        status.setText("$myName · $guardianCount Guardianes preparados")
        val root = Table()
        root.setFillParent(true)
        root.pad(6f)
        root.defaults().pad(2f)
        val title = Label("ARENA LAN · DUELO DE GUARDIANES", skin)
        title.setAlignment(Align.center)
        root.add(title).colspan(2).expandX().fillX().padBottom(4f)
        root.row()
        root.add(status).colspan(2).expandX().fillX().center()
        root.row()
        root.add(address).colspan(2).expandX().fillX().center()
        root.row()
        root.add(hostButton).width(160f).height(30f)
        root.add(joinButton).width(180f).height(38f)
        root.row()
        ipField.messageText = "IP del jugador que creó la sala"
        root.add(ipField).colspan(2).width(280f).height(28f)
        root.row()
        root.add(hpLabel).colspan(2).expandX().fillX().center().padTop(10f)
        root.row()
        root.add(turnLabel).colspan(2).expandX().fillX().center()
        root.row()
        root.add(attackButton).width(140f).height(34f)
        root.add(defendButton).width(150f).height(42f)
        root.row()
        root.add(backButton).colspan(2).width(130f).height(30f).padTop(2f)
        stage.addActor(root)

        hostButton.addListener(click { hostGame() })
        joinButton.addListener(click { joinGame() })
        attackButton.addListener(click { performAction("ATTACK") })
        defendButton.addListener(click { performAction("DEFEND") })
        backButton.addListener(click { Services.ScreenManager().popScreen() })
        updateUi()
    }

    private fun click(action: () -> Unit) = object : com.badlogic.gdx.scenes.scene2d.utils.ClickListener() {
        override fun clicked(event: com.badlogic.gdx.scenes.scene2d.InputEvent?, x: Float, y: Float) = action()
    }

    private fun hostGame() {
        if (gameStarted || server != null) return
        isHost = true
        status.setText("Creando sala… espera al otro jugador.")
        address.setText("Tu IP: ${localIp()}  ·  Puerto 47821")
        hostButton.isDisabled = true
        joinButton.isDisabled = true
        Thread({
            try {
                val listener = ServerSocket(47821)
                listener.soTimeout = 120000
                server = listener
                val client = listener.accept()
                socket = client
                writer = PrintWriter(client.getOutputStream(), true)
                writer?.println("HELLO|$myName|$myHp|$myAttackPower")
                gameStarted = true
                sendState()
                Gdx.app.postRunnable {
                    status.setText("¡Rival conectado!")
                    updateUi()
                }
                listen(client)
            } catch (e: Exception) {
                if (!closed.get()) Gdx.app.postRunnable {
                    status.setText("No se pudo crear la sala: ${e.message ?: "error de red"}")
                    hostButton.isDisabled = false
                    joinButton.isDisabled = false
                }
            }
        }, "lan-host").start()
    }

    private fun joinGame() {
        if (gameStarted || socket != null) return
        val ip = ipField.text.trim()
        if (ip.isEmpty()) {
            status.setText("Escribe la IP que aparece en el móvil anfitrión.")
            return
        }
        status.setText("Conectando con $ip…")
        hostButton.isDisabled = true
        joinButton.isDisabled = true
        Thread({
            try {
                val client = Socket()
                client.connect(java.net.InetSocketAddress(ip, 47821), 8000)
                socket = client
                writer = PrintWriter(client.getOutputStream(), true)
                writer?.println("HELLO|$myName|$myHp|$myAttackPower")
                gameStarted = true
                Gdx.app.postRunnable {
                    status.setText("Conectado. Esperando el turno…")
                    updateUi()
                }
                listen(client)
            } catch (e: Exception) {
                if (!closed.get()) Gdx.app.postRunnable {
                    status.setText("No se pudo conectar. Comprueba la IP y la misma Wi-Fi.")
                    hostButton.isDisabled = false
                    joinButton.isDisabled = false
                }
            }
        }, "lan-client").start()
    }

    private fun listen(client: Socket) {
        try {
            val reader = BufferedReader(InputStreamReader(client.getInputStream()))
            while (!closed.get()) {
                val line = reader.readLine() ?: break
                if (line.startsWith("HELLO|")) {
                    val parts = line.split("|")
                    if (parts.size >= 4) {
                        enemyName = parts[1].take(18)
                        enemyHp = parts[2].toIntOrNull() ?: enemyHp
                        enemyAttackPower = parts[3].toIntOrNull() ?: enemyAttackPower
                        Gdx.app.postRunnable {
                            status.setText("$myName vs $enemyName")
                            updateUi()
                            if (isHost) sendState()
                        }
                    }
                } else if (line.startsWith("STATE|")) {
                    val parts = line.split("|")
                    if (parts.size == 4) {
                        val hostHp = parts[1].toIntOrNull() ?: continue
                        val clientHp = parts[2].toIntOrNull() ?: continue
                        val hostTurn = parts[3].toIntOrNull() ?: continue
                        Gdx.app.postRunnable {
                            if (isHost) {
                                myHp = hostHp
                                enemyHp = clientHp
                                turn = hostTurn
                            } else {
                                myHp = clientHp
                                enemyHp = hostHp
                                turn = hostTurn
                            }
                            gameStarted = true
                            status.setText(if (myHp <= 0 || enemyHp <= 0) "¡Combate terminado!" else "Conexión LAN activa")
                            updateUi()
                        }
                    }
                } else if (line == "DEFEND" || line.startsWith("ATTACK|")) {
                    Gdx.app.postRunnable { receiveAction(line) }
                }
            }
            if (!closed.get()) Gdx.app.postRunnable {
                status.setText("Se perdió la conexión con el rival.")
                gameStarted = false
                updateUi()
            }
        } catch (_: Exception) {
            if (!closed.get()) Gdx.app.postRunnable {
                status.setText("Conexión interrumpida.")
                gameStarted = false
                updateUi()
            }
        }
    }

    private fun performAction(action: String) {
        if (!gameStarted || myHp <= 0 || enemyHp <= 0) return
        val myTurn = if (isHost) turn == 1 else turn == 2
        if (!myTurn) return
        if (action == "ATTACK") {
            enemyHp = (enemyHp - if (enemyDefending) (myAttackPower / 2).coerceAtLeast(5) else myAttackPower).coerceAtLeast(0)
            enemyDefending = false
            turn = if (isHost) 2 else 1
            if (isHost) sendState() else writer?.println("ATTACK|$myAttackPower")
        } else {
            defending = true
            turn = if (isHost) 2 else 1
            if (isHost) sendState() else writer?.println("DEFEND")
        }
        updateUi()
        if (enemyHp == 0) status.setText("¡Victoria! Has ganado el duelo.")
    }

    private fun receiveAction(action: String) {
        if (!isHost || turn != 2 || myHp <= 0 || enemyHp <= 0) return
        if (action.startsWith("ATTACK|")) {
            val damage = action.substringAfter("|").toIntOrNull() ?: enemyAttackPower
            myHp = (myHp - if (defending) (damage / 2).coerceAtLeast(5) else damage).coerceAtLeast(0)
            defending = false
        }
        if (action == "DEFEND") enemyDefending = true
        turn = 1
        sendState()
        updateUi()
        if (myHp == 0) status.setText("Has perdido el duelo.")
    }

    private fun sendState() {
        writer?.println("STATE|$myHp|$enemyHp|$turn")
    }

    private fun updateUi() {
        hpLabel.setText("$myName: $myHp HP     $enemyName: $enemyHp HP")
        val myTurn = gameStarted && if (isHost) turn == 1 else turn == 2
        turnLabel.setText(
            when {
                myHp <= 0 -> "Derrota"
                enemyHp <= 0 -> "Victoria"
                !gameStarted -> "Esperando partida"
                myTurn -> "¡Tu turno!"
                else -> "Turno del rival"
            }
        )
        attackButton.isDisabled = !myTurn || myHp <= 0 || enemyHp <= 0
        defendButton.isDisabled = !myTurn || myHp <= 0 || enemyHp <= 0
    }

    private fun localIp(): String {
        return try {
            NetworkInterface.getNetworkInterfaces().toList()
                .flatMap { it.inetAddresses.toList() }
                .filterIsInstance<Inet4Address>()
                .firstOrNull { !it.isLoopbackAddress && it.isSiteLocalAddress }
                ?.hostAddress ?: "No disponible"
        } catch (_: Exception) { "No disponible" }
    }

    override fun show() { Gdx.input.inputProcessor = stage }
    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.035f, 0.045f, 0.09f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        stage.act(delta)
        stage.draw()
    }
    override fun resize(width: Int, height: Int) { stage.viewport.update(width, height, true) }
    override fun pause() {}
    override fun resume() {}
    override fun hide() {
        if (Gdx.input.inputProcessor === stage) Gdx.input.inputProcessor = null
    }
    override fun dispose() {
        closed.set(true)
        try { socket?.close() } catch (_: Exception) {}
        try { server?.close() } catch (_: Exception) {}
        stage.dispose()
    }
}
