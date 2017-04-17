package org.nrg.dicom.mizer.service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Model of DicomEdit script.
 *
 * It has properties that should be encapsulated, like version.
 * Currently stored as a list of String statements.
 *
 */
public class DEScript {
    private final List<String> statements;
    private final String versionString;

    public DEScript( File f) throws AnonException {
        try (FileReader r = new FileReader(f)) {
            this.statements = readScript( r);
            this.versionString = parseVersionString();
        }
        catch( IOException e) {
            throw new AnonException( e);
        }
    }

    public DEScript( String scriptAsString) throws AnonException {
        try (StringReader r = new StringReader( scriptAsString)) {
            this.statements = readScript( r);
            this.versionString = parseVersionString();
        }
        catch( IOException e) {
            throw new AnonException( e);
        }
    }

    public DEScript( InputStream is) throws AnonException {
        try (BufferedReader r = new BufferedReader( new InputStreamReader(is))) {
            this.statements = readScript( r);
            this.versionString = parseVersionString();
        }
        catch( IOException e) {
            throw new AnonException( e);
        }
    }

    public String getVersionString() {
        return this.versionString;
    }

    protected List<String> readScript( Reader r) throws IOException {
        BufferedReader br = new BufferedReader(r);
        List<String> lines = new ArrayList<>();
        String line;
        while ((line = br.readLine()) != null) {
            lines.add(line);
        }
        return lines;
    }

    /**
     * Parse the version string out of the script file.
     *
     * Assumes the script file contains a line with format 'version "some-string"'. The version string is some-string
     * with the double-quotes removed.
     *
     * @return the version string or null if it is not found.
     */
    protected String parseVersionString() {
        String versionString = null;
        for( String statement: statements) {
            if( statement.startsWith("version")) {
                String[] tokens = statement.split("\\s");
                versionString = tokens[1];
                versionString = versionString.replaceAll("\"", "");
                break;
            }
        }
        return versionString;
    }

    public InputStream getInputStream() throws UnsupportedEncodingException {
        return new ByteArrayInputStream( asString().getBytes("UTF-8"));
    }

    public String asString() {
        StringBuilder sb = new StringBuilder();
        for( String s: statements) {
            sb.append(s).append("\n");
        }
        return sb.toString();
    }

}
