package org.nrg.dicom.mizer.objects;

import org.dcm4che2.data.DicomObject;
import org.dcm4che2.io.DicomInputStream;
import org.dcm4che2.io.StopTagInputHandler;
import org.dcm4che3.data.Attributes;
import org.dcm4che3.data.Sequence;
import org.dcm4che3.data.Tag;
import org.dcm4che3.data.UID;
import org.dcm4che3.data.VR;
import org.dcm4che3.io.DicomOutputStream;
import org.dcm4che3.util.UIDUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

public class Dcm4cheConvert {

    private Dcm4cheConvert() {

    }

    public static DicomObject toDcm4che2DicomObject(Attributes attrs) throws Exception {
        String sopClassUID = attrs.getString(Tag.SOPClassUID);
        String sopInstanceUID = attrs.getString(Tag.SOPInstanceUID);

        if (sopClassUID == null) {
            attrs.setString(Tag.SOPClassUID, VR.UI, UID.SecondaryCaptureImageStorage);
        }
        if (sopInstanceUID == null) {
            attrs.setString(Tag.SOPInstanceUID, VR.UI, UIDUtils.createUID());
        }

        // Step 1: Serialize dcm4che3 Attributes into byte[]
        String tsuid = UID.ExplicitVRLittleEndian;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (DicomOutputStream dos = new DicomOutputStream(baos,  tsuid)) {
            Attributes fmi = attrs.createFileMetaInformation(tsuid);

            dos.writeDataset(fmi, attrs);
        }

        // Step 2: Read back as dcm4che2 DicomObject
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        try (DicomInputStream dis = new DicomInputStream(bais)) {
            dis.setHandler(new StopTagInputHandler(Tag.PixelData));
            return dis.readDicomObject();
        }
    }

    public static Attributes toDcm4che3Attributes(DicomObject dicomObject) throws Exception {
        String sopClassUID = dicomObject.getString(org.dcm4che2.data.Tag.SOPClassUID);
        String sopInstanceUID = dicomObject.getString(org.dcm4che2.data.Tag.SOPInstanceUID);
        if (sopClassUID == null) {
            sopClassUID = UID.SecondaryCaptureImageStorage;
            dicomObject.putString(org.dcm4che2.data.Tag.SOPClassUID, org.dcm4che2.data.VR.UI, sopClassUID);
        }
        if (sopInstanceUID == null) {
            sopInstanceUID = UIDUtils.createUID();
            dicomObject.putString(org.dcm4che2.data.Tag.SOPInstanceUID, org.dcm4che2.data.VR.UI, sopInstanceUID);
        }

        dicomObject.initFileMetaInformation(UID.ImplicitVRLittleEndian);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (org.dcm4che2.io.DicomOutputStream dos = new org.dcm4che2.io.DicomOutputStream(baos)) {
            dos.writeDicomFile(dicomObject);
        }

        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        try (org.dcm4che3.io.DicomInputStream dis = new org.dcm4che3.io.DicomInputStream(bais)) {
            return dis.readDataset(-1, -1);
        }
    }

    public static String[] getNestedStrings(Attributes root, int[] tagPath) {
        if (tagPath == null || tagPath.length == 0)
            return null;

        if (tagPath.length == 1) {
            String s = root.getString(tagPath[0]);
            return new String[]{s};
        }

        Attributes current = root;

        for (int i = 0; i < tagPath.length - 1; i++) {
            int tag = tagPath[i];

            if ((i + 1) < tagPath.length && isItemIndex(tagPath[i + 1])) {
                int itemIndex = tagPath[i + 1];
                Sequence seq = current.getSequence(tag);
                if (seq == null || itemIndex >= seq.size())
                    return null;
                current = seq.get(itemIndex);
                i++; // skip the index
            } else {
                // 非法路径
                return null;
            }
        }

        int finalTag = tagPath[tagPath.length - 1];
        return current.getStrings(finalTag);
    }

    private static boolean isItemIndex(int tag) {
        return tag < 0x00080000; // 非法 DICOM tag，判定为 item index
    }

    public static void setNestedString(Attributes root, int[] tagPath, VR vr, String value) {
        if (tagPath.length < 1) return;

        Attributes current = root;
        for (int i = 0; i < tagPath.length - 1; i++) {
            int tag = tagPath[i];

            if ((i + 1) < tagPath.length && isItemIndex(tagPath[i + 1])) {
                // 当前是序列，下一位是 item 索引
                int itemIndex = tagPath[i + 1];
                Sequence seq = current.getSequence(tag);
                if (seq == null) {
                    seq = current.newSequence(tag, itemIndex + 1);
                }
                // 补齐 item 数量
                while (seq.size() <= itemIndex) {
                    seq.add(new Attributes());
                }
                current = seq.get(itemIndex);
                i++; // 跳过 item index
            } else {
                // 非序列层级 — DICOM 路径非法
                throw new IllegalArgumentException("路径中包含非序列层级，无法解析 tagPath");
            }
        }

        int finalTag = tagPath[tagPath.length - 1];
        current.setString(finalTag, vr, value);
    }

    public static void setNestedFloat(Attributes attrs, int[] tagPath, VR vr, float value) {
        Attributes current = attrs;

        for (int i = 0; i < tagPath.length - 1; i++) {
            int tag = tagPath[i];
            Sequence seq = current.getSequence(tag);
            if (seq == null) {
                seq = current.newSequence(tag, 1);
                seq.add(new Attributes());
            } else if (seq.isEmpty()) {
                seq.add(new Attributes());
            }
            current = seq.get(0);
        }

        current.setFloat(tagPath[tagPath.length - 1], vr, value);
    }

    public static void setNestedBytes(Attributes attrs, int[] tagPath, VR vr, byte[] value) {
        Attributes current = attrs;

        for (int i = 0; i < tagPath.length - 1; i++) {
            int tag = tagPath[i];
            Sequence seq = current.getSequence(tag);
            if (seq == null) {
                seq = current.newSequence(tag, 1);
                seq.add(new Attributes());
            } else if (seq.isEmpty()) {
                seq.add(new Attributes());
            }
            current = seq.get(0);
        }

        current.setBytes(tagPath[tagPath.length - 1], vr, value);
    }

    public static void removeNestedTag(Attributes attrs, int[] tagPath) {
        if (tagPath == null || tagPath.length < 1) return;

        Attributes current = attrs;
        for (int i = 0; i < tagPath.length - 2; i += 2) {
            int sequenceTag = tagPath[i];
            int itemIndex = tagPath[i + 1];
            Sequence seq = current.getSequence(sequenceTag);
            if (seq == null || seq.size() <= itemIndex) return;
            current = seq.get(itemIndex);
        }

        current.remove(tagPath[tagPath.length - 1]);
    }

    public static boolean containsNestedTag(Attributes attrs, int[] tagPath) {
        if (attrs == null || tagPath == null || tagPath.length < 1) return false;

        if (tagPath.length == 1) {
            return attrs.contains(tagPath[0]);
        }
        Attributes current = attrs;
        for (int i = 0; i < tagPath.length; i++) {
            int tag = tagPath[i];

            if (i == tagPath.length - 1) {
                return current.contains(tag);
            }

            Sequence seq = current.getSequence(tag);
            if (seq == null) {
                return false;
            }
            i++;
            if (i >= tagPath.length-1) {
                return !seq.isEmpty();
            }

            if (seq.isEmpty()) {
                return false;
            }
            current = seq.get(tagPath[i]);
            if (current == null) return false;
        }
        return false;
    }

    public static Attributes getNestedAttribute(Attributes attrs, int[] tagPath) {
        Attributes current = attrs;
        for (int i = 0; i < tagPath.length-1; i++) {
            int tag = tagPath[i];

            Sequence seq = current.getSequence(tag);
            if (seq == null || seq.isEmpty()) {
                return null;
            }

            i++;
            if (tagPath[i] >= seq.size()) {
                return null;
            }
            current = seq.get(tagPath[i]);
            if (current == null) {
                return null;
            }
        }
        return current;
    }

    public static Attributes copyAttributesWithTag(Attributes dataset, int tag) {
        if (!dataset.contains(tag)) {
            return null;
        }
        Attributes copy = new Attributes(1);
        VR vr = dataset.getVR(tag);
        Object value = dataset.getValue(tag);
        copy.setValue(tag, vr, value);
        return copy;
    }
}