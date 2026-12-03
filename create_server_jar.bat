:: Build the project
call build_project.bat

:: Construct jar specific to the Sifr server
jar -cvfe ./production/SifrServer.jar sifr.Server -C ./bin/ ./sifr/Server.class -C ./bin/ ./sifr/ClientConnection.class -C ./bin/ ./sifr/Message.class -C ./bin/ ./sifr/MessageType.class