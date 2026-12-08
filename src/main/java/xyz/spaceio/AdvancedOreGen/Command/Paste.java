/*
 * Decompiled with CFR 0.152.
 */
package xyz.spaceio.AdvancedOreGen.Command;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;

public class Paste {
    private static final String POST_URL = "http://pastebin.com/api/api_post.php";
    private static final String USER_AGENT = "Mozilla/5.0";
    private static String developer_key = "Set your key there!";
    private String code = "";
    private String fileName = "";
    private Expire expire;
    private Visibility visibility;
    private Language language;

    public Paste(String string, String string2, Visibility visibility, Expire expire, Language language) {
        this.code = string;
        this.fileName = string2;
        this.visibility = visibility;
        this.expire = expire;
        this.language = language;
    }

    public PasteResult upload() {
        String string;
        String string2 = "";
        URL uRL = new URL(POST_URL);
        HttpURLConnection httpURLConnection = (HttpURLConnection)uRL.openConnection();
        httpURLConnection.setRequestMethod("POST");
        httpURLConnection.setRequestProperty("User-Agent", USER_AGENT);
        httpURLConnection.setRequestProperty("Accept-Language", "en-US,en;q=0.5");
        httpURLConnection.setDoOutput(true);
        DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
        dataOutputStream.writeBytes(this.getURLParameters());
        dataOutputStream.flush();
        dataOutputStream.close();
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
        while ((string = bufferedReader.readLine()) != null) {
            string2 = string2 + string;
        }
        bufferedReader.close();
        if (string2.contains("pastebin.com")) {
            return new PasteResult("", string2, true);
        }
        return new PasteResult(string2, "", false);
    }

    public String getURLParameters() {
        String string = "api_option=paste&api_dev_key=" + developer_key + "&api_paste_private=" + this.visibility.id + "&api_paste_name=" + this.fileName + "&api_paste_format=" + this.language.apiName + "&api_paste_code=" + this.code;
        if (this.expire != Expire.NEVER) {
            string = string + "&api_expire_date=" + this.expire.apiName;
        }
        return string;
    }

    public Language getLanguage() {
        return this.language;
    }

    public void setLanguage(Language language) {
        this.language = language;
    }

    public Visibility getVisibility() {
        return this.visibility;
    }

    public void setVisibility(Visibility visibility) {
        this.visibility = visibility;
    }

    public Expire getExpire() {
        return this.expire;
    }

    public void setExpire(Expire expire) {
        this.expire = expire;
    }

    public String getFileName() {
        return this.fileName;
    }

    public void setFileName(String string) {
        this.fileName = string;
    }

    public String getCode() {
        return this.code;
    }

    public void setCode(String string) {
        this.code = string;
    }

    public void setCode(File file) {
        String string;
        BufferedReader bufferedReader = new BufferedReader(new FileReader(file));
        while ((string = bufferedReader.readLine()) != null) {
            this.code = this.code + string + "\n";
        }
        bufferedReader.close();
    }

    public static void setDeveloperKey(String string) {
        developer_key = string;
    }

    public String toString() {
        HashMap<String, String> hashMap = new HashMap<String, String>();
        hashMap.put("code", this.code);
        hashMap.put("name", this.fileName);
        hashMap.put("expire", this.expire.name());
        hashMap.put("visibility", this.visibility.name());
        hashMap.put("language", this.language.name());
        return "Pastebin" + ((Object)hashMap).toString();
    }

    public static enum Visibility {
        PUBLIC(0),
        UNLISTED(1),
        PRIVATE(2);

        private int id;

        private Visibility(int n2) {
            this.id = n2;
        }

        public int getID() {
            return this.id;
        }
    }

    public static enum Expire {
        NEVER("N"),
        TEN_MINUTES("10M"),
        ONE_HOUR("1H"),
        ONE_DAY("1D"),
        ONE_WEEK("1W"),
        TWO_WEEKS("2W"),
        ONE_MONTH("1M");

        private String apiName;

        private Expire(String string2) {
            this.apiName = string2;
        }

        public String getAPIName() {
            return this.apiName;
        }
    }

    public static enum Language {
        CS("4cs"),
        ACME("6502acme"),
        KICKASS("6502kickass"),
        TASM("6502tasm"),
        ABAP("abap"),
        ACTIONSCRIPT("actionscript"),
        ACTIONSCRIPT3("actionscript3"),
        ADA("ada"),
        AIMMS("aimms"),
        ALGOL68("algol68"),
        APACHE("apache"),
        APPLESCRIPT("applescript"),
        APT_SOURCES("apt_sources"),
        ARM("arm"),
        ASM("asm"),
        ASP("asp"),
        ASYMPTOTE("asymptote"),
        AUTOCONF("autoconf"),
        AUTOHOTKEY("autohotkey"),
        AUTOIT("autoit"),
        AVISYNTH("avisynth"),
        AWK("awk"),
        BASCOMAVR("bascomavr"),
        BASH("bash"),
        BASIC4GL("basic4gl"),
        DOS("dos"),
        BIBTEX("bibtex"),
        BLITZBASIC("blitzbasic"),
        B3D("b3d"),
        BMX("bmx"),
        BNF("bnf"),
        BOO("boo"),
        BF("bf"),
        C("c"),
        C_WINAPI("c_winapi"),
        C_MAC("c_mac"),
        CIL("cil"),
        CSHARP("csharp"),
        CPP("cpp"),
        CPPWINAPI("cpp-winapi"),
        CPPQT("cpp-qt"),
        C_LOADRUNNER("c_loadrunner"),
        CADDCL("caddcl"),
        CADLISP("cadlisp"),
        CEYLON("ceylon"),
        CFDG("cfdg"),
        CHAISCRIPT("chaiscript"),
        CHAPEL("chapel"),
        CLOJURE("clojure"),
        KLONEC("klonec"),
        KLONECPP("klonecpp"),
        CMAKE("cmake"),
        COBOL("cobol"),
        COFFEESCRIPT("coffeescript"),
        CFM("cfm"),
        CSS("css"),
        CUESHEET("cuesheet"),
        D("d"),
        DART("dart"),
        DCL("dcl"),
        DCPU16("dcpu16"),
        DCS("dcs"),
        DELPHI("delphi"),
        OXYGENE("oxygene"),
        DIFF("diff"),
        DIV("div"),
        DOT("dot"),
        E("e"),
        EZT("ezt"),
        ECMASCRIPT("ecmascript"),
        EIFFEL("eiffel"),
        EMAIL("email"),
        EPC("epc"),
        ERLANG("erlang"),
        EUPHORIA("euphoria"),
        FSHARP("fsharp"),
        FALCON("falcon"),
        FILEMAKER("filemaker"),
        FO("fo"),
        F1("f1"),
        FORTRAN("fortran"),
        FREEBASIC("freebasic"),
        FREESWITCH("freeswitch"),
        GAMBAS("gambas"),
        GML("gml"),
        GDB("gdb"),
        GENERO("genero"),
        GENIE("genie"),
        GETTEXT("gettext"),
        GO("go"),
        GROOVY("groovy"),
        GWBASIC("gwbasic"),
        HASKELL("haskell"),
        HAXE("haxe"),
        HICEST("hicest"),
        HQ9PLUS("hq9plus"),
        HTML4STRICT("html4strict"),
        HTML5("html5"),
        ICON("icon"),
        IDL("idl"),
        INI("ini"),
        INNO("inno"),
        INTERCAL("intercal"),
        IO("io"),
        ISPFPANEL("ispfpanel"),
        J("j"),
        JAVA("java"),
        JAVA5("java5"),
        JAVASCRIPT("javascript"),
        JCL("jcl"),
        JQUERY("jquery"),
        JSON("json"),
        JULIA("julia"),
        KIXTART("kixtart"),
        KOTLIN("kotlin"),
        LATEX("latex"),
        LDIF("ldif"),
        LB("lb"),
        LSL2("lsl2"),
        LISP("lisp"),
        LLVM("llvm"),
        LOCOBASIC("locobasic"),
        LOGTALK("logtalk"),
        LOLCODE("lolcode"),
        LOTUSFORMULAS("lotusformulas"),
        LOTUSSCRIPT("lotusscript"),
        LSCRIPT("lscript"),
        LUA("lua"),
        M68K("m68k"),
        MAGIKSF("magiksf"),
        MAKE("make"),
        MAPBASIC("mapbasic"),
        MARKDOWN("markdown"),
        MATLAB("matlab"),
        MIRC("mirc"),
        MMIX("mmix"),
        MODULA2("modula2"),
        MODULA3("modula3"),
        EVPAC("68000devpac"),
        MPASM("mpasm"),
        MXML("mxml"),
        MYSQL("mysql"),
        NAGIOS("nagios"),
        NETREXX("netrexx"),
        NEWLISP("newlisp"),
        NGINX("nginx"),
        NIMROD("nimrod"),
        TEXT("text"),
        NSIS("nsis"),
        OBERON2("oberon2"),
        OBJECK("objeck"),
        OBJC("objc"),
        OCAMLBRIEF("ocaml-brief"),
        OCAML("ocaml"),
        OCTAVE("octave"),
        OOREXX("oorexx"),
        PF("pf"),
        GLSL("glsl"),
        OOBAS("oobas"),
        ORACLE11("oracle11"),
        ORACLE8("oracle8"),
        OZ("oz"),
        PARASAIL("parasail"),
        PARIGP("parigp"),
        PASCAL("pascal"),
        PAWN("pawn"),
        PCRE("pcre"),
        PER("per"),
        PERL("perl"),
        PERL6("perl6"),
        PHP("php"),
        PHPBRIEF("php-brief"),
        PIC16("pic16"),
        PIKE("pike"),
        PIXELBENDER("pixelbender"),
        PLI("pli"),
        PLSQL("plsql"),
        POSTGRESQL("postgresql"),
        POSTSCRIPT("postscript"),
        POVRAY("povray"),
        POWERSHELL("powershell"),
        POWERBUILDER("powerbuilder"),
        PROFTPD("proftpd"),
        PROGRESS("progress"),
        PROLOG("prolog"),
        PROPERTIES("properties"),
        PROVIDEX("providex"),
        PUPPET("puppet"),
        PUREBASIC("purebasic"),
        PYCON("pycon"),
        PYTHON("python"),
        PYS60("pys60"),
        Q("q"),
        QBASIC("qbasic"),
        QML("qml"),
        RSPLUS("rsplus"),
        RACKET("racket"),
        RAILS("rails"),
        RBS("rbs"),
        REBOL("rebol"),
        REG("reg"),
        REXX("rexx"),
        ROBOTS("robots"),
        RPMSPEC("rpmspec"),
        RUBY("ruby"),
        GNUPLOT("gnuplot"),
        RUST("rust"),
        SAS("sas"),
        SCALA("scala"),
        SCHEME("scheme"),
        SCILAB("scilab"),
        SCL("scl"),
        SDLBASIC("sdlbasic"),
        SMALLTALK("smalltalk"),
        SMARTY("smarty"),
        SPARK("spark"),
        SPARQL("sparql"),
        SQF("sqf"),
        SQL("sql"),
        STANDARDML("standardml"),
        STONESCRIPT("stonescript"),
        SCLANG("sclang"),
        SWIFT("swift"),
        SYSTEMVERILOG("systemverilog"),
        TSQL("tsql"),
        TCL("tcl"),
        TERATERM("teraterm"),
        THINBASIC("thinbasic"),
        TYPOSCRIPT("typoscript"),
        UNICON("unicon"),
        USCRIPT("uscript"),
        UPC("upc"),
        URBI("urbi"),
        VALA("vala"),
        VBNET("vbnet"),
        VBSCRIPT("vbscript"),
        VEDIT("vedit"),
        VERILOG("verilog"),
        VHDL("vhdl"),
        VIM("vim"),
        VISUALPROLOG("visualprolog"),
        VB("vb"),
        VISUALFOXPRO("visualfoxpro"),
        WHITESPACE("whitespace"),
        WHOIS("whois"),
        WINBATCH("winbatch"),
        XBASIC("xbasic"),
        XML("xml"),
        XORG_CONF("xorg_conf"),
        XPP("xpp"),
        YAML("yaml"),
        Z80("z80"),
        ZXBASIC("zxbasic");

        private String apiName;

        private Language(String string2) {
            this.apiName = string2;
        }

        public String getAPIName() {
            return this.apiName;
        }
    }

    public class PasteResult {
        private String errorMessage = "";
        private String pasteURL = "";
        private boolean valid = false;

        public PasteResult(String string, String string2, boolean bl) {
            this.errorMessage = string;
            this.pasteURL = string2;
            this.valid = bl;
        }

        public String getErrorMessage() {
            return this.errorMessage;
        }

        public String getPasteURL() {
            return this.pasteURL;
        }

        public boolean isValid() {
            return this.valid;
        }

        public String toString() {
            if (this.valid) {
                return this.pasteURL;
            }
            return this.errorMessage;
        }
    }
}

