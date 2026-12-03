:: Build the project
call build_project.bat

:: Construct jar specific to the Sifr client
jar -cvfe ./production/SifrClient.jar sifr.Client -C ./bin/ ./sifr/Client.class -C ./bin/ ./sifr/Message.class -C ./bin/ ./sifr/MessageType.class