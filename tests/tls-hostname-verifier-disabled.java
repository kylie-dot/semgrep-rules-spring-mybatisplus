package com.example.test;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSession;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;

public class TlsHostnameVerifierTest {

    public void badCases() {
        // ruleid: tls-hostname-verifier-disabled
        HttpsURLConnection.setDefaultHostnameVerifier(new HostnameVerifier() {
            public boolean verify(String hostname, SSLSession session) {
                return true;
            }
        });

        // ruleid: tls-hostname-verifier-disabled
        HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);

        // ruleid: tls-hostname-verifier-disabled
        HttpsURLConnection.setDefaultHostnameVerifier(NoopHostnameVerifier.INSTANCE);

        // ruleid: tls-hostname-verifier-disabled
        HttpsURLConnection.setDefaultHostnameVerifier(
            SSLConnectionSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER
        );
    }

    public void goodCases() {
        // ok: tls-hostname-verifier-disabled
        HttpsURLConnection.setDefaultHostnameVerifier(HttpsURLConnection.getDefaultHostnameVerifier());

        // ok: tls-hostname-verifier-disabled
        HostnameVerifier verifier = new HostnameVerifier() {
            public boolean verify(String hostname, SSLSession session) {
                return HttpsURLConnection.getDefaultHostnameVerifier().verify(hostname, session);
            }
        };
    }
}
