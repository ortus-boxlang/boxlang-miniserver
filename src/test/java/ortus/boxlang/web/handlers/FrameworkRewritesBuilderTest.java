/**
 * [BoxLang]
 *
 * Copyright [2023] [Ortus Solutions, Corp]
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package ortus.boxlang.web.handlers;

import static com.google.common.truth.Truth.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import io.undertow.Undertow;
import io.undertow.server.handlers.resource.PathResourceManager;
import io.undertow.server.handlers.resource.ResourceManager;
import ortus.boxlang.web.MiniServer;

/**
 * Tests the URL rewrite rules, specifically that script templates with path info (BL-2824) are never rewritten.
 */
public class FrameworkRewritesBuilderTest {

	private static Undertow							server;
	private static int								port;
	private static ResourceManager					previousResourceManager;
	private static final AtomicReference<String>	seenPath	= new AtomicReference<>();
	private static final HttpClient					client		= HttpClient.newHttpClient();

	@BeforeAll
	static void setUp( @TempDir Path webroot ) throws Exception {
		Files.writeString( webroot.resolve( "test.cfm" ), "x" );
		Files.writeString( webroot.resolve( "style.css" ), "x" );
		Files.createDirectories( webroot.resolve( "app" ) );
		Files.writeString( webroot.resolve( "app/index.cfm" ), "x" );

		previousResourceManager		= MiniServer.resourceManager;
		MiniServer.resourceManager	= new PathResourceManager( webroot );

		server						= Undertow.builder()
		    .addHttpListener( 0, "127.0.0.1" )
		    .setHandler( new FrameworkRewritesBuilder().build( Map.of( "fileName", "index.bxm" ) ).wrap( exchange -> {
										    seenPath.set( exchange.getRelativePath() );
										    exchange.setStatusCode( 200 );
										    exchange.endExchange();
									    } ) )
		    .build();
		server.start();
		port = ( ( java.net.InetSocketAddress ) server.getListenerInfo().get( 0 ).getAddress() ).getPort();
	}

	@AfterAll
	static void tearDown() {
		server.stop();
		MiniServer.resourceManager = previousResourceManager;
	}

	/** Sends the raw path and returns the path the downstream handler saw. */
	private static String request( String rawPath ) throws Exception {
		seenPath.set( null );
		HttpResponse<String> response = client.send(
		    HttpRequest.newBuilder( URI.create( "http://127.0.0.1:" + port + rawPath ) ).build(),
		    HttpResponse.BodyHandlers.ofString() );
		assertThat( response.statusCode() ).isEqualTo( 200 );
		return seenPath.get();
	}

	@DisplayName( "Script templates with any path info shape are never rewritten (BL-2824)" )
	@ParameterizedTest
	@ValueSource( strings = {
	    "/test.cfm",
	    "/test.cfm/",
	    "/test.cfm//",
	    "/test.cfm///",
	    "/test.cfm////",
	    "/test.cfm/a",
	    "/test.cfm/a/",
	    "/test.cfm/a//",
	    "/test.cfm//a",
	    "/test.cfm///a///b",
	    "/test.cfm/a/b/c.json",
	    "/missing.cfm/",
	    "/missing.cfm//",
	    "/missing.cfm///",
	    "/missing.cfm/a/b",
	    "/TEST.CFM/",
	    "/Test.Cfm//",
	    "/app/index.cfm/",
	    "/app/index.cfm//",
	    "/a/b/c/index.cfm/x/",
	    "/api.cfc/",
	    "/api.cfc//",
	    "/api.cfc/method",
	    "/page.cfs/",
	    "/page.cfml/",
	    "/page.cfml//",
	    "/index.bxm/",
	    "/index.bxm//",
	    "/index.bxm/a/b",
	    "/script.bxs/",
	    "/script.bxs//",
	    "/script.bx/",
	    "/script.bx/a"
	} )
	void testScriptWithPathInfo_neverRewritten( String path ) throws Exception {
		assertThat( request( path ) ).isEqualTo( path );
	}

	@DisplayName( "Non-script routes that do not exist are rewritten to the framework file" )
	@ParameterizedTest
	@ValueSource( strings = { "/some/route", "/some/route/", "/users/42", "/foo.json", "/foo.txt/" } )
	void testUnknownRoute_isRewritten( String path ) throws Exception {
		assertThat( request( path ) ).isEqualTo( "/index.bxm" + path );
	}

	@DisplayName( "Existing static files and directories are not rewritten" )
	@ParameterizedTest
	@ValueSource( strings = { "/style.css", "/app", "/app/" } )
	void testExistingResources_notRewritten( String path ) throws Exception {
		assertThat( request( path ) ).isEqualTo( path );
	}

	@DisplayName( "Reserved paths are not rewritten" )
	@ParameterizedTest
	@ValueSource( strings = { "/favicon.ico", "/ws", "/ws/room", "/.well-known/acme-challenge/x" } )
	void testReservedPaths_notRewritten( String path ) throws Exception {
		assertThat( request( path ) ).isEqualTo( path );
	}

	@DisplayName( "A script extension in the middle of a name is not treated as a script" )
	@Test
	void testExtensionLookalike_isRewritten() throws Exception {
		assertThat( request( "/foo.cfmx" ) ).isEqualTo( "/index.bxm/foo.cfmx" );
		assertThat( request( "/foo.cfm.txt/" ) ).isEqualTo( "/index.bxm/foo.cfm.txt/" );
	}
}
