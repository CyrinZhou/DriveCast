package com.example.carwithin;

import org.junit.Test;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

public class YadeaProtocolTest {
    @Test public void startupMatchesVerifiedWireBytes() {
        assertArrayEquals(new byte[]{0x59,0x44,0x3c,0,0,0,16,16,0,0,0,8,5,(byte)0x9a,(byte)0xf0,-1,0,0,5,(byte)0x9a,(byte)0x91,0x4b,0x4a},YadeaProtocol.start());
        assertArrayEquals(new byte[]{0x59,0x44,0x3c,0,0,0,8,0x13,0,0,0,0,0x57,0x4b,0x4a},YadeaProtocol.end());
        List<YadeaProtocol.Control> messages = new ArrayList<>();
        byte[] startup=YadeaProtocol.startup();
        new YadeaProtocol.Reader().accept(startup,startup.length,messages::add);
        assertEquals(2,messages.size());
        assertEquals(0x1f,messages.get(0).type());
        assertEquals(0x10,messages.get(1).type());
    }
    @Test public void reassemblesEveryTcpSplitAndCoalescedReplies() {
        byte[] reply = {0x59,0x44,0x4c,0,0,0,16,0x20,0,0,0,8,3,32,1,(byte)128,0,15,2,10,0x43,0x4b,0x4a};
        byte[] end = {0x59,0x44,0x4c,0,0,0,8,0x23,0,0,0,0,0x77,0x4b,0x4a};
        for (int split=0;split<=reply.length;split++) {
            YadeaProtocol.Reader parser = new YadeaProtocol.Reader();
            List<YadeaProtocol.Control> messages=new ArrayList<>();
            parser.accept(new byte[]{9,8},2,messages::add);
            parser.accept(reply,split,messages::add);
            byte[] rest=Avc.join(Arrays.copyOfRange(reply,split,reply.length),end);
            parser.accept(rest,rest.length,messages::add);
            assertEquals("split "+split,2,messages.size());
            assertEquals(0x20,messages.get(0).type());
            assertEquals(0x23,messages.get(1).type());
        }
        // Other firmware excludes two bytes from the declared outer length.
        reply[6]=14; reply[20]-=2;
        List<YadeaProtocol.Control> messages=new ArrayList<>();
        new YadeaProtocol.Reader().accept(reply,reply.length,messages::add);
        assertEquals(1,messages.size());
    }
    @Test public void ignoresCorruptionAndInvalidLengthsWithoutLosingNextFrame() {
        byte[] invalid=YadeaProtocol.start();invalid[20]^=1;
        byte[] garbage=ByteBuffer.allocate(12).put(new byte[]{0x59,0x44,0x4c}).putInt(Integer.MAX_VALUE).put((byte)0x20).putInt(Integer.MAX_VALUE).array();
        byte[] input=Avc.join(Avc.join(invalid,garbage),YadeaProtocol.end());
        List<YadeaProtocol.Control> messages=new ArrayList<>();
        new YadeaProtocol.Reader().accept(input,input.length,messages::add);
        assertEquals(1,messages.size());assertEquals(0x13,messages.get(0).type());
    }
    @Test public void crcAndFragmentsRebuildOriginalJpeg() throws Exception {
        assertEquals(0x4b37,YadeaProtocol.crc16("123456789".getBytes(StandardCharsets.US_ASCII)));
        byte[] image=new byte[YadeaProtocol.MAX_JPEG];new Random(3).nextBytes(image);
        List<byte[]> packets=new ArrayList<>();AtomicInteger clock=new AtomicInteger(17);
        YadeaProtocol.image(image,-1,clock::getAndIncrement,packets::add);
        byte[] decoded=new byte[image.length];int index=0;
        for(byte[] packet:packets) {
            ByteBuffer b=ByteBuffer.wrap(packet);
            assertTrue(packet.length<=1469);
            assertEquals(0x1a,b.get(7));
            assertEquals(YadeaProtocol.crc16(image),(b.get(12)&255)|((b.get(13)&255)<<8));
            int length=b.getShort(14)&65535,offset=b.getInt(24);
            assertEquals(-1,b.getInt(16));assertEquals(image.length,b.getInt(20));
            assertEquals(17+index,b.getInt(28));assertEquals(index++*1434,offset);
            System.arraycopy(packet,32,decoded,offset,length);
        }
        assertArrayEquals(image,decoded);
        assertThrows(IllegalArgumentException.class,()->YadeaProtocol.image(new byte[81921],0,()->0,packets::add));
    }
    @Test public void usesReportedRegionsForAllPanelSizesAndBoundsRate() {
        for(int[] size:new int[][]{{480,272},{800,384},{800,400},{800,480},{960,384},{1280,640},{1024,448},{1024,600}}) {
            byte[] payload=ByteBuffer.allocate(8).putShort((short)size[0]).putShort((short)size[1]).putInt(30).array();
            YadeaProtocol.Display d=YadeaProtocol.display(payload,StreamProfile.yadea(800,384));
            assertNotNull(d);assertEquals(size[0],d.width());assertEquals(size[1],d.height());assertEquals(10,d.fps());
        }
        assertNull(YadeaProtocol.display(new byte[7],StreamProfile.yadea(800,384)));
        assertNull(YadeaProtocol.display(new byte[8],StreamProfile.yadea(800,384)));
    }
    @Test public void keepsExistingSavedTransportIdsAndMatchesOnlyYadeaNames() {
        assertEquals(27,StreamProfile.Transport.ZXMOTO_500RR_TCP.ordinal());
        for(int[] size:new int[][]{{480,272},{800,384},{960,384},{1024,448}}) {
            StreamProfile profile=StreamProfile.yadea(size[0],size[1]);
            assertEquals(profile,StreamProfile.decode(profile.encode()));assertTrue(profile.isYadea());
        }
        for(String name:new String[]{"YD","AP YD123456","AP_YD_001122","YD_AP_001122","AP-YD-001122","YD123456","YADEA-AB12","DIRECT-aB-YD1234"}) assertTrue(name,DeviceCatalog.yadeaCandidate(name));
        for(String name:new String[]{"Home","DIRECT-9c4h1234","YD neighbor wifi","ZEEHO-ABCDEF"}) assertFalse(name,DeviceCatalog.yadeaCandidate(name));
    }
    @Test public void reconnectRequiresSavedSsidAndBssidTogether() {
        String selected="AP YD123456", address="aa:bb:cc:dd:ee:ff";
        assertTrue(DeviceCatalog.matchesYadeaNetwork(selected,address,selected,address.toUpperCase(Locale.ROOT)));
        assertTrue(DeviceCatalog.matchesYadeaNetwork(selected,address,null,null));
        assertFalse(DeviceCatalog.matchesYadeaNetwork(selected,"11:22:33:44:55:66",selected,address));
        assertFalse(DeviceCatalog.matchesYadeaNetwork("AP YD999999",address,selected,address));
        assertFalse(DeviceCatalog.matchesYadeaNetwork("Home",address,null,null));
        assertFalse(DeviceCatalog.matchesYadeaNetwork(selected,"02:00:00:00:00:00",null,null));
        assertFalse(DeviceCatalog.matchesYadeaNetwork(selected,null,selected,address));
        assertFalse(DeviceCatalog.matchesYadeaNetwork(null,address,selected,address));
    }
}
