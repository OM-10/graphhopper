set dotenv-load := true
set windows-shell := ["powershell.exe", "-NoLogo", "-Command"]
set shell := ["bash", "-eu", "-c"]

java_xmx := env_var_or_default("JAVA_XMX", "16g")
config   := env_var_or_default("GH_CONFIG", "config-example.yml")
osm      := env_var_or_default("GH_OSM", "data/region.osm.pbf")
graph    := env_var_or_default("GH_GRAPH", "graph-cache")
port     := env_var_or_default("GH_PORT", "8989")
profile  := env_var_or_default("GH_PROFILE", "ibc")
jar      := "web/target/graphhopper-web-12.0-SNAPSHOT.jar"
opts     := "-Xmx" + java_xmx + " -Xms" + java_xmx

default:
    @just --list

# Build shaded web JAR
build:
    mvn -pl web -am package -DskipTests

# CRANC custom unit tests
test:
    mvn -pl core test "-Dtest=OSMLtsRatingParserTest,OSMAadtVolumeParserTest,CustomBikeProfilesParserTest,DirectionHandlerTest"

# Import OSM → graph cache
import:
    java {{ opts }} \
      -Ddw.graphhopper.datareader.file={{ osm }} \
      -Ddw.graphhopper.graph.location={{ graph }} \
      -jar {{ jar }} import {{ config }}

# Start web server
server:
    java {{ opts }} \
      -Ddw.graphhopper.datareader.file={{ osm }} \
      -Ddw.graphhopper.graph.location={{ graph }} \
      -jar {{ jar }} server {{ config }}

# Smoke route (server must be running)
route from="33.4484,-112.0740" to="33.4500,-112.0700":
    curl -fsS "http://localhost:{{ port }}/route?profile={{ profile }}&point={{ from }}&point={{ to }}"

# Wipe Maven targets
clean:
    mvn clean
