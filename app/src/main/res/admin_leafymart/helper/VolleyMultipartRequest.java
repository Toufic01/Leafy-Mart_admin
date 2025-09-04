package com.admin_leafymart.helper;

import com.android.volley.AuthFailureError;
import com.android.volley.Response;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.VolleyLog; // For logging

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.HashMap; // Keep for headers map

public abstract class VolleyMultipartRequest extends StringRequest {

    private static final String TWO_HYPHENS = "--";
    private static final String LINE_END = "\r\n";
    // It's generally better to make the boundary slightly more unique per request instance
    // or ensure it cannot appear in the data itself. System.currentTimeMillis() is usually fine.
    private final String boundary;

    private final Map<String, String> headers;

    public VolleyMultipartRequest(int method, String url,
                                  Response.Listener<String> listener,
                                  Response.ErrorListener errorListener) {
        super(method, url, listener, errorListener);
        this.headers = new HashMap<>();
        // Generate a boundary for this specific request instance
        this.boundary = "apiclient-" + System.currentTimeMillis();
    }

    /**
     * Override this to provide custom headers.
     */
    @Override
    public Map<String, String> getHeaders() throws AuthFailureError {
        return headers.isEmpty() ? super.getHeaders() : headers;
    }

    /**
     * Call this to add custom headers to the request.
     * @param newHeaders Map of headers to add.
     */
    public void addHeaders(Map<String, String> newHeaders) {
        if (newHeaders != null) {
            this.headers.putAll(newHeaders);
        }
    }

    /**
     * Classes extending VolleyMultipartRequest must implement this method
     * to provide the file parts to be uploaded.
     * @return A map of String (parameter name) to DataPart (file data).
     * @throws AuthFailureError can be thrown if there's an issue preparing the data.
     */
    protected abstract Map<String, DataPart> getByteData() throws AuthFailureError;

    /**
     * Returns the Content-Type header for multipart/form-data requests.
     */
    @Override
    public String getBodyContentType() {
        return "multipart/form-data;boundary=" + boundary;
    }

    /**
     * Constructs the body of the multipart request, combining text parameters
     * (obtained from getParams()) and file data (obtained from getByteData()).
     */
    @Override
    public byte[] getBody() throws AuthFailureError {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            // --- Part 1: Text Parameters ---
            // This will call the getParams() method overridden in the anonymous class
            // instance in ProductsFragment (or any other implementing class).
            Map<String, String> textParams = getParams();
            if (textParams != null && !textParams.isEmpty()) {
                for (Map.Entry<String, String> entry : textParams.entrySet()) {
                    buildTextPart(bos, entry.getKey(), entry.getValue());
                }
            } else {
                VolleyLog.d("VolleyMultipartRequest: No text parameters provided by getParams().");
            }

            // --- Part 2: File Data ---
            Map<String, DataPart> fileParts = getByteData();
            if (fileParts != null && !fileParts.isEmpty()) {
                for (Map.Entry<String, DataPart> entry : fileParts.entrySet()) {
                    buildFilePart(bos, entry.getValue(), entry.getKey());
                }
            } else {
                VolleyLog.d("VolleyMultipartRequest: No file data provided by getByteData().");
            }

            // --- Part 3: Closing Boundary ---
            bos.write((TWO_HYPHENS + boundary + TWO_HYPHENS + LINE_END).getBytes("UTF-8"));

            return bos.toByteArray();

        } catch (IOException e) {
            VolleyLog.e(e, "IOException writing to ByteArrayOutputStream in VolleyMultipartRequest");
            // Wrap the IOException in an AuthFailureError, as this is what Volley expects
            // from getBody() if there's a problem that prevents body construction.
            throw new AuthFailureError("IOException assembling multipart body: " + e.getMessage(), e);
        } finally {
            try {
                bos.close();
            } catch (IOException e) {
                VolleyLog.e(e, "IOException closing ByteArrayOutputStream in VolleyMultipartRequest");
            }
        }
    }

    /**
     * Builds a text part for the multipart request.
     * @param bos The ByteArrayOutputStream to write to.
     * @param parameterName The name of the text parameter.
     * @param parameterValue The value of the text parameter.
     * @throws IOException If an I/O error occurs.
     */
    private void buildTextPart(ByteArrayOutputStream bos, String parameterName, String parameterValue) throws IOException {
        bos.write((TWO_HYPHENS + boundary + LINE_END).getBytes("UTF-8"));
        bos.write(("Content-Disposition: form-data; name=\"" + parameterName + "\"" + LINE_END).getBytes("UTF-8"));
        bos.write(("Content-Type: text/plain; charset=UTF-8" + LINE_END).getBytes("UTF-8"));
        bos.write((LINE_END).getBytes("UTF-8"));
        bos.write(parameterValue.getBytes("UTF-8"));
        bos.write((LINE_END).getBytes("UTF-8"));
    }

    /**
     * Builds a file part for the multipart request.
     * @param bos The ByteArrayOutputStream to write to.
     * @param dataFile The DataPart object containing file information.
     * @param inputName The name of the file input parameter.
     * @throws IOException If an I/O error occurs.
     */
    private void buildFilePart(ByteArrayOutputStream bos, DataPart dataFile, String inputName) throws IOException {
        bos.write((TWO_HYPHENS + boundary + LINE_END).getBytes("UTF-8"));
        bos.write(("Content-Disposition: form-data; name=\"" +
                inputName + "\"; filename=\"" + dataFile.getFileName() + "\"" + LINE_END).getBytes("UTF-8"));

        String contentType = dataFile.getType();
        if (contentType == null || contentType.trim().isEmpty()) {
            contentType = "application/octet-stream"; // Default if not specified
        }
        bos.write(("Content-Type: " + contentType + LINE_END).getBytes("UTF-8"));
        // Content-Transfer-Encoding: binary is often implied for files or can be added if server requires
        bos.write((LINE_END).getBytes("UTF-8")); // Extra line before binary data

        bos.write(dataFile.getContent());
        bos.write((LINE_END).getBytes("UTF-8"));
    }

    /**
     * Represents a file part to be uploaded.
     */
    public static class DataPart {
        private final String fileName;
        private final byte[] content;
        private final String type; // MIME type

        /**
         * Constructor for DataPart with a default MIME type of "application/octet-stream".
         * @param fileName The name of the file.
         * @param content The byte content of the file.
         */
        public DataPart(String fileName, byte[] content) {
            this(fileName, content, "application/octet-stream");
        }

        /**
         * Constructor for DataPart.
         * @param fileName The name of the file.
         * @param content The byte content of the file.
         * @param type The MIME type of the file (e.g., "image/jpeg").
         */
        public DataPart(String fileName, byte[] content, String type) {
            this.fileName = fileName;
            this.content = content;
            this.type = type;
        }

        public String getFileName() { return fileName; }
        public byte[] getContent() { return content; }
        public String getType() { return type; }
    }
}
